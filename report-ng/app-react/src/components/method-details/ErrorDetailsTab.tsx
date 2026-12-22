/*
 * Testerra
 *
 * (C) 2026, Selina Natschke, Deutsche Telekom MMS GmbH, Deutsche Telekom AG
 *
 * Deutsche Telekom AG and all other contributors /
 * copyright owners license this file to you under the Apache
 * License, Version 2.0 (the "License"); you may not use this
 * file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

import {useMemo, useState} from "react";
import {useOutletContext} from "react-router-dom";
import type {MethodDetails} from "../../model/MethodDetails.ts";
import type {ErrorContext, LayoutCheckContext, StackTraceCause} from "../../model/report-model/framework_pb.ts";
import {StatusService} from "../../model/status-service.tsx";
import {
    Accordion,
    AccordionDetails,
    AccordionSummary,
    Box,
    IconButton,
    Stack,
    Typography,
    useTheme,
} from "@mui/material";
import ContentCopyIcon from "@mui/icons-material/ContentCopy";
import ExpandMoreIcon from "@mui/icons-material/ExpandMore";
import {ClassName, classNameConverter} from "../../utils/classNameConverter.ts";
import ReportCard from "../../widgets/ReportCard.tsx";
import ReportSnackbar from "../../widgets/ReportSnackbar.tsx";
import LayoutComparison from "../LayoutComparison.tsx";
import CodeView from "../CodeView.tsx";

type ErrorDetail = {
    failureAspect: MethodDetails["failureAspects"][number];
    errorContext?: ErrorContext;
    layoutCheckContext?: LayoutCheckContext;
};

const ErrorDetailsTab = () => {
    const methodDetail = useOutletContext<MethodDetails | undefined>();
    const theme = useTheme();
    const [stackTraceCopiedSnackbarOpen, setStackTraceCopiedSnackbarOpen] = useState(false);
    const [stackTraceCopyFailed, setStackTraceCopyFailed] = useState(false);

    const errorDetails = useMemo<ErrorDetail[]>(() => {
        if (!methodDetail) {
            return [];
        }

        const errorContexts = methodDetail.errorContexts;
        const layoutContexts = methodDetail.methodContext.layoutCheckContext ?? [];

        return methodDetail.failureAspects.map((failureAspect, index) => {
            const errorContext = errorContexts[index];
            const layoutCheckContext = layoutContexts.find(ctx => ctx.errorContextId === errorContext?.id);
            return {failureAspect, errorContext, layoutCheckContext};
        });
    }, [methodDetail]);

    const composeStackTraceText = (stackTrace: StackTraceCause[] = []) => {
        return stackTrace
            .map(cause => {
                const header = `${cause.className ?? ""}: ${cause.message ?? ""}`.trim();
                const lines = cause.stackTraceElements ?? [];
                return lines.length > 0 ? `${header}\n    ${lines.join("\n    ")}` : header;
            })
            .join("\n");
    };

    const handleCopyStackTrace = async (stackTrace: StackTraceCause[] = []) => {
        // navigator.clipboard is undefined in insecure contexts (e.g. file:// or plain HTTP)
        try {
            await navigator.clipboard.writeText(composeStackTraceText(stackTrace));
            setStackTraceCopyFailed(false);
        } catch {
            setStackTraceCopyFailed(true);
        }
        setStackTraceCopiedSnackbarOpen(true);
    };

    if (!methodDetail) {
        return;
    }

    return (
        <>
            <Stack spacing={6}>
                {errorDetails.map((errorDetail, index) => {
                    const statusColor = StatusService.getColor(methodDetail.methodContext.resultStatus ?? "");
                    const stackTrace = errorDetail.errorContext?.stackTrace ?? [];
                    const scriptSource = errorDetail.errorContext?.scriptSource;

                    return (
                        <ReportCard
                            key={`${errorDetail.failureAspect.identifier}-${index}`}
                            testId="error-details-card"
                            headerTestId="error-details-header"
                            sxCard={{boxShadow: 4}}
                            sxHeader={theme.custom.errorDetails.cardHeader(statusColor)}
                            sxContent={{p: 2}}
                            label={(
                                <Box>
                                    <Typography data-testid="error-details-title" variant="h5" sx={theme.custom.errorDetails.title}>
                                        {errorDetail.failureAspect.relevantCause?.className
                                            ? `${classNameConverter(errorDetail.failureAspect.relevantCause.className, ClassName.simpleName)}: `
                                            : ""}
                                        {errorDetail.failureAspect.message}
                                    </Typography>
                                    {errorDetail.layoutCheckContext && (
                                        <LayoutComparison layoutCheckContext={errorDetail.layoutCheckContext}/>)}
                                </Box>
                            )}
                            details={(
                                <Box data-testid="error-details-origin">
                                    <Typography variant="subtitle2" sx={theme.custom.errorDetails.detailsTitle} color="text.secondary">
                                        Origin ({scriptSource?.fileName ?? "unknown"})
                                    </Typography>
                                    <CodeView source={scriptSource}/>
                                </Box>
                            )}
                            content={(
                                <>
                                    <Stack direction="row" sx={theme.custom.errorDetails.stackHeader}>
                                        <Typography variant="subtitle2" color="text.secondary">Stacktrace</Typography>
                                        <IconButton
                                            size="small"
                                            title="Copy to clipboard"
                                            onClick={() => {
                                                void handleCopyStackTrace(stackTrace);
                                            }}
                                        >
                                            <ContentCopyIcon fontSize="small"/>
                                        </IconButton>
                                    </Stack>
                                    <Stack data-testid="error-details-stacktrace">
                                        {stackTrace.map((cause, causeIndex) => {
                                            const stackTraceElements = cause.stackTraceElements ?? [];
                                            const stackTraceSource = {
                                                fileName: cause.className ?? "StackTrace",
                                                lines: stackTraceElements.map((line, lineIndex) => ({
                                                    line,
                                                    lineNumber: lineIndex + 1,
                                                })),
                                            };

                                            return (
                                                <Accordion key={`cause-${causeIndex}`} data-testid="error-details-stacktrace-cause" disableGutters>
                                                    <AccordionSummary data-testid="error-details-stacktrace-expand" expandIcon={<ExpandMoreIcon/>}>
                                                    <Typography variant="body2" sx={theme.custom.errorDetails.stackCauseTitle}>
                                                            {cause.className
                                                                ? classNameConverter(cause.className, ClassName.simpleName)
                                                                : "UnknownClass"}
                                                            {cause.message ? `: ${cause.message}` : ""}
                                                        </Typography>
                                                    </AccordionSummary>
                                                <AccordionDetails sx={theme.custom.errorDetails.accordionDetails}>
                                                        {stackTraceElements.length > 0 ? (
                                                            <CodeView source={stackTraceSource} showNumbers={false} markingName={methodDetail.methodContext.contextValues?.name}/>
                                                        ) : (
                                                            <Typography variant="body2" color="text.secondary">
                                                                No stack trace elements available.
                                                            </Typography>
                                                        )}
                                                    </AccordionDetails>
                                                </Accordion>
                                            );
                                        })}
                                    </Stack>
                                </>
                            )}
                        />
                    );
                })}
            </Stack>
            <ReportSnackbar
                open={stackTraceCopiedSnackbarOpen}
                text={stackTraceCopyFailed
                    ? "Copying is not available here. Open the report via HTTPS or localhost."
                    : "Stacktrace copied to clipboard"}
                onClose={() => setStackTraceCopiedSnackbarOpen(false)}
            />
        </>
    );
};

export default ErrorDetailsTab;
