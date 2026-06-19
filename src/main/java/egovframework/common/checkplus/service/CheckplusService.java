package egovframework.common.checkplus.service;

import java.util.HashMap;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.ui.Model;

public interface CheckplusService {

    public String handleSkipSuccess(String purpose, 
                                   HttpServletRequest request,
                                   HttpServletResponse response,
                                   HttpSession session, 
                                   Model model);

    public String handleSuccess(String purpose,
                                HashMap mapresult,
                                HttpServletRequest request,
                                HttpServletResponse response,
                                HttpSession session,
                                Model model);
}
