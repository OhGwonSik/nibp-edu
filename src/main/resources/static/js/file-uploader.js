(function (global) {
  const STORAGE_PREFIX = 'tempUploadKey_';
  const DEFAULT_CHUNK_SIZE = 5 * 1024 * 1024;

  const FileUploadManager = {
    instances: new Map(),
    readyCallbacks: [],
    initialized: false,

    init() {
      const elements = document.querySelectorAll('.file-uploader-component');
      elements.forEach((el) => this.registerElement(el));
      this.initialized = true;
      this.readyCallbacks.forEach((cb) => cb());
      this.readyCallbacks = [];
    },

    onReady(callback) {
      if (typeof callback !== 'function') return;
      if (this.initialized) {
        callback();
      } else {
        this.readyCallbacks.push(callback);
      }
    },

    registerElement(element) {
      if (!element) return;
      const uploaderId = element.dataset.uploaderId;
      if (!uploaderId || this.instances.has(uploaderId)) {
        return;
      }

      const instance = {
        id: uploaderId,
        element,
        files: [],
        isUploading: false,
        config: this.buildConfig(element),
      };

      instance.targetId = this.resolveTargetId(instance, element.dataset.targetId);
      this.instances.set(uploaderId, instance);

      if (!instance.config.readOnly) {
        this.bindEvents(instance);
      } else {
        const uploaderArea = instance.element.querySelector('.upload-content');
        if (uploaderArea) {
          uploaderArea.classList.add('read-only');
        }
      }

      this.fetchFiles(uploaderId);
    },

    buildConfig(element) {
      const parseNumber = (value, fallback = null) => {
        const parsed = parseInt(value, 10);
        return isNaN(parsed) ? fallback : parsed;
      };

      const allowedExtensions = (element.dataset.allowedExtensions || '')
        .split(',')
        .map((ext) => ext.trim().toLowerCase())
        .filter((ext) => ext.length > 0);

      const maxFileSizeMb = parseNumber(element.dataset.maxFileSize, null);
      const maxFileCount = parseNumber(element.dataset.maxFileCount, null);
      const chunkSize = parseNumber(element.dataset.chunkSize, DEFAULT_CHUNK_SIZE);

      return {
        uploaderId: element.dataset.uploaderId,
        targetType: element.dataset.targetType,
        rfrncSeCd: element.dataset.rfrncSeCd || '',
        allowedExtensions,
        maxFileSizeBytes: maxFileSizeMb ? maxFileSizeMb * 1024 * 1024 : null,
        maxFileCount,
        readOnly: element.dataset.readOnly === 'true',
        uploadUrl: element.dataset.uploadUrl || '/api/common/file/chunk',
        listUrl: element.dataset.listUrl || '/api/common/file/list',
        deleteUrl: element.dataset.deleteUrl || '/api/common/file/delete',
        chunkSize: chunkSize > 0 ? chunkSize : DEFAULT_CHUNK_SIZE,
      };
    },

    bindEvents(instance) {
      const fileInput = instance.element.querySelector('.file-input');
      const selectBtn = instance.element.querySelector('.file-select-btn');

      if (selectBtn && fileInput) {
        selectBtn.addEventListener('click', (e) => {
          e.preventDefault();
          fileInput.click();
        });
      }

      if (fileInput) {
        fileInput.addEventListener('change', (event) => {
          const files = Array.from(event.target.files || []);
          if (files.length) {
            this.handleFiles(instance, files);
          }
          fileInput.value = '';
        });
      }

      const fileList = instance.element.querySelector('.file-list');
      if (fileList && !instance.config.readOnly) {
        fileList.addEventListener('click', (event) => {
          const action = event.target.closest('[data-action="delete-file"]');
          if (action) {
            const fileId = action.dataset.fileId;
            if (fileId) {
              this.deleteFile(instance, fileId);
            }
          }
        });
      }
    },

    resolveTargetId(instance, provided) {
      if (provided && provided !== 'temp') {
        return provided;
      }
      const tempKey = this.getTempId(instance.id);
      instance.element.dataset.targetId = tempKey;
      return tempKey;
    },

    getTempId(uploaderId) {
      const storageKey = STORAGE_PREFIX + uploaderId;
      let existing = sessionStorage.getItem(storageKey);
      if (!existing) {
        existing = `temp-${Date.now()}-${Math.random().toString(36).substring(2, 8)}`;
        sessionStorage.setItem(storageKey, existing);
      }
      return existing;
    },

    clearTempId(uploaderId) {
      sessionStorage.removeItem(STORAGE_PREFIX + uploaderId);
      const instance = this.instances.get(uploaderId);
      if (instance) {
        instance.targetId = null;
      }
    },

    getTargetId(uploaderId) {
      const instance = this.instances.get(uploaderId);
      if (!instance) {
        return this.getTempId(uploaderId);
      }
      if (!instance.targetId) {
        instance.targetId = this.resolveTargetId(instance, instance.element.dataset.targetId);
      }
      return instance.targetId;
    },

    setTargetId(uploaderId, targetId) {
      const instance = this.instances.get(uploaderId);
      if (!instance) return;
      instance.targetId = targetId;
      instance.element.dataset.targetId = targetId;
    },

    isUploading(uploaderId) {
      const instance = this.instances.get(uploaderId);
      return instance ? instance.isUploading : false;
    },

    refresh(uploaderId) {
      if (this.instances.has(uploaderId)) {
        this.fetchFiles(uploaderId);
      }
    },

    handleFiles(instance, files) {
      if (instance.isUploading) {
        this.updateGuide(instance, '다른 파일이 업로드 중입니다.', true);
        return;
      }

      const validFiles = [];
      for (const file of files) {
        const validationResult = this.validateFile(instance, file, validFiles.length);
        if (!validationResult.valid) {
          this.updateGuide(instance, validationResult.message, true);
          continue;
        }
        validFiles.push(file);
      }

      if (!validFiles.length) {
        return;
      }

      this.updateGuide(instance, '');
      this.setUploading(instance, true);

      let sequence = Promise.resolve();
      validFiles.forEach((file) => {
        sequence = sequence.then(() => this.uploadFile(instance, file));
      });

      sequence
        .then(() => {
          this.updateGuide(instance, '업로드가 완료되었습니다.');
          this.fetchFiles(instance.id);
        })
        .catch((error) => {
          console.error(error);
          this.updateGuide(instance, error.message || '파일 업로드 중 오류가 발생했습니다.', true);
        })
        .finally(() => {
          this.setUploading(instance, false);
        });
    },

    validateFile(instance, file, uploadingCount) {
      if (!file) {
        return { valid: false, message: '파일 정보를 확인할 수 없습니다.' };
      }
      const { allowedExtensions, maxFileSizeBytes, maxFileCount } = instance.config;

      if (maxFileCount && instance.files.length + uploadingCount >= maxFileCount) {
        return { valid: false, message: `파일은 최대 ${maxFileCount}개까지 업로드할 수 있습니다.` };
      }

      if (maxFileSizeBytes && file.size > maxFileSizeBytes) {
        const mb = (maxFileSizeBytes / (1024 * 1024)).toFixed(1);
        return { valid: false, message: `파일 크기는 최대 ${mb}MB까지 허용됩니다.` };
      }

      if (allowedExtensions.length) {
        const ext = (file.name.split('.').pop() || '').toLowerCase();
        if (!allowedExtensions.includes(ext)) {
          return { valid: false, message: `허용되지 않는 확장자입니다. (${allowedExtensions.join(', ')})` };
        }
      }

      return { valid: true, message: '' };
    },

    async uploadFile(instance, file) {
      if (!file || file.size === 0) {
        throw new Error('비어있는 파일은 업로드할 수 없습니다.');
      }

      const chunkSize = instance.config.chunkSize;
      const totalChunks = Math.max(Math.ceil(file.size / chunkSize), 1);
      const identifier = `${instance.targetId}-${file.name}-${file.size}-${file.lastModified}`;

      for (let chunkNumber = 1; chunkNumber <= totalChunks; chunkNumber++) {
        const start = (chunkNumber - 1) * chunkSize;
        const end = Math.min(file.size, start + chunkSize);
        const chunk = file.slice(start, end);

        const formData = new FormData();
        formData.append('file', chunk, file.name);
        formData.append('resumableChunkNumber', chunkNumber);
        formData.append('resumableTotalChunks', totalChunks);
        formData.append('resumableIdentifier', identifier);
        formData.append('resumableFilename', file.name);
        formData.append('fileSize', file.size);
        formData.append('targetId', this.getTargetId(instance.id));
        if (instance.config.rfrncSeCd) {
          formData.append('rfrncSeCd', instance.config.rfrncSeCd);
        }

        const response = await fetch(instance.config.uploadUrl, {
          method: 'POST',
          body: formData,
        });

        if (!response.ok) {
          const errorText = await response.text();
          throw new Error(errorText || `${file.name} 업로드에 실패했습니다.`);
        }

        this.updateGuide(
          instance,
          `${file.name} 업로드 중... (${chunkNumber}/${totalChunks})`,
        );
      }
    },

    async fetchFiles(uploaderId) {
      const instance = this.instances.get(uploaderId);
      if (!instance || !instance.targetId) return;

      const params = new URLSearchParams({
        targetId: instance.targetId,
      });

      if (instance.config.rfrncSeCd) {
        params.append('rfrncSeCd', instance.config.rfrncSeCd);
      }

      try {
        const response = await fetch(`${instance.config.listUrl}?${params.toString()}`);
        if (!response.ok) {
          throw new Error('파일 목록을 불러오지 못했습니다.');
        }
        const data = await response.json();
        instance.files = Array.isArray(data) ? data : [];
        this.renderFileList(instance);
      } catch (error) {
        console.error(error);
        this.updateGuide(instance, error.message || '파일 목록 조회 중 오류가 발생했습니다.', true);
      }
    },

    renderFileList(instance) {
      const listContainer = instance.element.querySelector('.file-list');
      if (!listContainer) return;

      if (!instance.files.length) {
        listContainer.innerHTML = '<p class="text_muted">첨부된 파일이 없습니다.</p>';
        return;
      }

      const fragments = instance.files
        .map((file) => {
          const sizeText = this.formatFileSize(file.fileSize);
          const deleteAction = instance.config.readOnly
            ? ''
            : `<a href="javascript:;" class="icon_del" data-action="delete-file" data-file-id="${file.fileId}">삭제</a>`;
          return `
            <p data-file-id="${file.fileId}">
              <span class="file-meta">
                <strong>${file.fileNm || file.fileName}</strong>
                <span>${sizeText}</span>
              </span>
              <span class="file-actions">
                ${deleteAction}
              </span>
            </p>
          `;
        })
        .join('');

      listContainer.innerHTML = fragments;
    },

    deleteFile(instance, fileId) {
      if (!confirm('해당 파일을 삭제하시겠습니까?')) {
        return;
      }
      const url = new URL(instance.config.deleteUrl, window.location.origin);
      url.searchParams.append('fileId', fileId);

      fetch(url.toString(), { method: 'DELETE' })
        .then((res) => {
          if (!res.ok) {
            throw new Error('파일 삭제에 실패했습니다.');
          }
          this.fetchFiles(instance.id);
        })
        .catch((error) => {
          console.error(error);
          this.updateGuide(instance, error.message || '파일 삭제 중 오류가 발생했습니다.', true);
        });
    },

    updateGuide(instance, message, isError = false) {
      const guideElement = instance.element.querySelector('.file-guide');
      if (!guideElement) return;
      guideElement.textContent = message || '';
      guideElement.classList.toggle('error', !!isError);
    },

    formatFileSize(bytes) {
      if (!bytes) return '0 B';
      const units = ['B', 'KB', 'MB', 'GB', 'TB'];
      const i = Math.floor(Math.log(bytes) / Math.log(1024));
      return `${(bytes / Math.pow(1024, i)).toFixed(2)} ${units[i]}`;
    },

    setUploading(instance, uploading) {
      instance.isUploading = uploading;
      const uploaderArea = instance.element.querySelector('.upload-content');
      if (uploaderArea) {
        uploaderArea.classList.toggle('is-uploading', uploading);
      }
    },
  };

  document.addEventListener('DOMContentLoaded', () => FileUploadManager.init());
  global.FileUploadManager = FileUploadManager;
})(window);
