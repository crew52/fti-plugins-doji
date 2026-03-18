package com.fti.doji.controllers;

import com.qcadoo.mes.materialFlowResources.constants.MaterialFlowResourcesConstants;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class DojisController {

    @RequestMapping(value = "doji" + "/productionOrder.pdf", method = RequestMethod.GET)
    public final ModelAndView productionOrderPdf(@RequestParam("id") final String id) {
        ModelAndView mav = new ModelAndView();

        mav.setViewName("productionOrderPdf");
        mav.addObject("id", id);

        return mav;
    }
}
