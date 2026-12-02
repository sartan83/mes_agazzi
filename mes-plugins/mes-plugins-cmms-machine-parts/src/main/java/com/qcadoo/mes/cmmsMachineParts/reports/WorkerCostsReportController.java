package com.qcadoo.mes.cmmsMachineParts.reports;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.qcadoo.localization.api.utils.DateUtils;
import com.qcadoo.mes.cmmsMachineParts.constants.SourceCostReportFilterFields;
import com.qcadoo.model.api.DataDefinitionService;

@Controller
public class WorkerCostsReportController {

    @Autowired
    private DataDefinitionService dataDefinitionService;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DateUtils.L_DATE_FORMAT);

    @RequestMapping(value = "/cmmsMachineParts/workerCosts.xls", method = RequestMethod.GET)
    public ModelAndView generatePlannedEventsReport(@RequestParam("sourceCost") final Long sourceCost, @RequestParam("dateFrom") String dateFromString, @RequestParam("dateTo") String dateToString) {
        HashMap<String, Object> filtersMap = new HashMap<>();

        filtersMap.put(SourceCostReportFilterFields.FROM_DATE, parseDate(dateFromString));
        filtersMap.put(SourceCostReportFilterFields.TO_DATE, parseDate(dateToString));
        filtersMap.put(SourceCostReportFilterFields.SOURCE_COST, sourceCost);

        return new ModelAndView("workerCostsXlsView", "filtersMap", filtersMap);
    }

    private static Date parseDate(final String date) {
        return Date.from(LocalDate.parse(date, DATE_FORMATTER).atStartOfDay(ZoneId.systemDefault()).toInstant());
    }

}
