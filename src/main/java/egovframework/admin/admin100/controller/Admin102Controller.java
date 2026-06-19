package egovframework.admin.admin100.controller;

// 미사용 기능으로 비활성화
// @Slf4j
// @RestController
// @RequiredArgsConstructor
// @RequestMapping("/api/admin/admin102")
public class Admin102Controller {
	// private final Admin102Service admin102Service;

	// // 유저리스트 필터링 조회
	// @PostMapping("/expired-user/list/filter") // 민감정보 있어서 post로
	// @CheckMenuPermission(permission = PermissionType.READ)
	// public ResponseEntity<ApiResponse<PageInfo<Admin102ResponseDto>>> selectUserWithFilter(@LogParam @Valid @RequestBody Admin102filterDto filter) {
	// 	log.info("Searching organizations with filter: {}", filter);

	// 	PageInfo<Admin102ResponseDto> response = admin102Service.selectUserWithFilter(filter);
	// 	return ResponseEntity.ok(ApiResponse.success(response));
	// }

	// // 유저정보 조회
	// @PostMapping("/expired-user/detail")
	// @CheckMenuPermission(permission = PermissionType.READ)
	// public ResponseEntity<ApiResponse<Admin102_1ResponseUserDetailDto>> selectAdmin102_1UserDetail(@LogParam @Valid @RequestBody Admin102_1ReqeustUserDetailDto admin102_1RequestUserDetailDto) {
	// 	Admin102_1ResponseUserDetailDto response = admin102Service.selectAdmin102_1UserDetail(admin102_1RequestUserDetailDto);
	// 	return ResponseEntity.ok(ApiResponse.success(response));
	// }

	// // 휴면계정 해제
	// @PostMapping("/expired-user/update")
	// @CheckMenuPermission(permission = PermissionType.WRITE)
	// public ResponseEntity<ApiResponse<String>> updateExpiredUser(@LogParam @RequestBody List<Long> userOids) {
	// 	admin102Service.updateExpiredUser(userOids);
	// 	return ResponseEntity.ok(ApiResponse.success("휴면해제가 완료되었습니다."));
	// }
}
