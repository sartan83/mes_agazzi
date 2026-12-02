package com.qcadoo.mes.cmmsMachineParts.listeners;

import com.qcadoo.localization.api.utils.DateUtils;
import com.qcadoo.mes.cmmsMachineParts.constants.SourceCostReportFilterFields;
import com.qcadoo.model.api.Entity;
import com.qcadoo.view.api.ComponentState;
import com.qcadoo.view.api.ComponentState.MessageType;
import com.qcadoo.view.api.ViewDefinitionState;
import com.qcadoo.view.api.components.FormComponent;
import com.qcadoo.view.constants.QcadooViewConstants;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

@Service
public class SourceCostReportsListeners {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DateUtils.L_DATE_FORMAT)
            .withZone(ZoneId.systemDefault());

    public void generateReport(final ViewDefinitionState view, final ComponentState state, final String args[]) {
        FormComponent form = (FormComponent) view.getComponentByReference(QcadooViewConstants.L_FORM);
        form.performEvent(view, "save");

        if (args != null && args.length > 0) {
            Entity filter = form.getPersistedEntityWithIncludedFormValues();

            if (filter.isValid()) {
                Entity sourceCost = filter.getBelongsToField(SourceCostReportFilterFields.SOURCE_COST);
                Date dateFrom = filter.getDateField(SourceCostReportFilterFields.FROM_DATE);
                Date dateTo = filter.getDateField(SourceCostReportFilterFields.TO_DATE);
                if (dateFrom.after(dateTo)) {
                    view.addMessage("cmmsMachineParts.workerCostsReport.error.wrongDateOrder", MessageType.FAILURE);
                    return;
                }
                String reportType = args[0];

                switch (reportType) {
                    case "workerCosts":
                        generateWorkerCostsReport(view, sourceCost, dateFrom, dateTo);
                        break;
                    case "timeReport":
                        generateTimeReport(sourceCost, dateFrom, dateTo);
                        break;

                    case "partsCosts":
                        generatePartsCosts(sourceCost, dateFrom, dateTo);
                        break;

                    default: {
                        throw new IllegalArgumentException(String.format("Unknow event to generate report: '%s'", reportType));
                    }
                }
            }
        }
    }

    private void generatePartsCosts(Entity sourceCost, Date dateFrom, Date dateTo) {
    }

    private void generateTimeReport(Entity sourceCost, Date dateFrom, Date dateTo) {
    }

    private void generateWorkerCostsReport(ViewDefinitionState view, Entity sourceCost, Date dateFrom, Date dateTo) {
        String url = "/cmmsMachineParts/workerCosts.xls?sourceCost=" + (sourceCost == null ? "" : sourceCost.getId()) + "&dateFrom=" + DATE_FORMATTER.format(Instant.ofEpochMilli(dateFrom.getTime())) + "&dateTo=" + DATE_FORMATTER.format(Instant.ofEpochMilli(dateTo.getTime()));
        view.redirectTo(url, true, false);
    }
}
