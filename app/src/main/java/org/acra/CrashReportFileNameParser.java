package org.acra;

/* JADX INFO: loaded from: classes.dex */
final class CrashReportFileNameParser {
    CrashReportFileNameParser() {
    }

    public boolean isSilent(String reportFileName) {
        return reportFileName.contains(ACRAConstants.SILENT_SUFFIX);
    }

    public boolean isApproved(String reportFileName) {
        return isSilent(reportFileName) || reportFileName.contains("-approved");
    }
}
