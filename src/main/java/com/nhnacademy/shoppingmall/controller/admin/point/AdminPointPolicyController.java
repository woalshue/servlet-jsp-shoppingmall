package com.nhnacademy.shoppingmall.controller.admin.point;

import com.nhnacademy.shoppingmall.common.constant.ApplicationConst;
import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.controller.BaseController;
import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.service.PointService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
@RequestMapping(method = RequestMapping.Method.POST, value = "/admin/point/policy.do")
@Transactional
public class AdminPointPolicyController implements BaseController {

    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {

        PointService pointService = (PointService) req.getServletContext().getAttribute(ApplicationConst.POINT_SERVICE);

        String rateParam = req.getParameter("rate");
        if (Objects.isNull(rateParam) || rateParam.isBlank()) {
            throw new PointPolicyException("rateParam cannot be null OR blank");
        }

        double rate;

        try {
            rate = Double.parseDouble(rateParam);
        } catch (NumberFormatException e) {
            log.error("error while formating rate");
            throw new PointPolicyException("Invalid number format");
        }

        pointService.updatePolicy(rate);

        return "redirect:/admin/index.do";
    }
}
