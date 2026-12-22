/*
 * Testerra
 *
 * (C) 2026, Martin Großmann, Deutsche Telekom MMS GmbH, Deutsche Telekom AG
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
import Echart from "../../widgets/Echart";
import React, {useCallback} from "react";
import ReportCard from "../../widgets/ReportCard";
import type {ExecutionStatistics} from "../../model/ExecutionStatistics";
import {StatusService, type ResultStatus} from "../../model/status-service";
import {ClassName, classNameConverter} from "../../utils/classNameConverter";
import {ResultStatusType} from "../../model/report-model/framework_pb";
import {escapeHtml} from "../../utils/escapeHtml";
import type {CallbackDataParams} from "echarts/types/dist/shared";
import {createSearchParams, useNavigate} from "react-router-dom";
import {buildChartTooltip, buildTooltipStatusBadge} from "../../utils/chartTooltip";
import {reportTheme} from "../../layout/reportTheme.tsx";
import Box from "@mui/material/Box";

interface DashboardClassesChartProps {
    execStatistics: ExecutionStatistics;
    selectedStatus: string | null;
}

const DashboardClassesChartCard: React.FC<DashboardClassesChartProps> = ({execStatistics, selectedStatus}) => {
    const navigate = useNavigate();
    const statuses = StatusService.getRelevantStatuses()
        .filter(status => !selectedStatus || StatusService.getLabel(status) === selectedStatus);

    const failureStatuses = [ResultStatusType.FAILED, ResultStatusType.FAILED_EXPECTED];
    const classes = execStatistics.classStatistics
        .map(classStatistics => {
            const failureCount = classStatistics.getSummarizedStatusCount(failureStatuses);
            const skippedCount = classStatistics.getStatusCount(ResultStatusType.SKIPPED);

            // priority: 0 - failed/expected failed, 1 - no errors but skipped, 2 passed tests only
            const priority = failureCount > 0 ? 0 : skippedCount > 0 ? 1 : 2;

            return {
                classStatistics,
                // see if current filter has results
                visible: statuses.some(status =>
                    classStatistics.getSummarizedStatusCount(StatusService.getGroup(status)) > 0
                ),
                priority,
                // status count is only set for failure & skipped classes
                statusCount: priority === 0 ? failureCount : priority === 1 ? skippedCount : 0,
                simpleName: classNameConverter(classStatistics.classIdentifier, ClassName.simpleName),
            };
        })
        .filter(classData => classData.visible)
        .sort((a, b) => {
            // priority status sorting
            if (a.priority !== b.priority) {
                return a.priority - b.priority;
            }

            // Within failure and skipped groups, sort classes by descending status count
            const statusCountDifference = b.statusCount - a.statusCount;
            if (statusCountDifference !== 0) {
                return statusCountDifference;
            }

            // alphabetic sorting
            const simpleNameDifference = a.simpleName.localeCompare(b.simpleName);
            return simpleNameDifference
                || a.classStatistics.classIdentifier.localeCompare(b.classStatistics.classIdentifier);
        })
        .map(classData => classData.classStatistics);

    interface BarDataItem {
        value: number;
        status: ResultStatus;
    }

    const createSeries = (status: ResultStatus) => ({
        name: StatusService.getLabel(status),
        type: 'bar',
        barMaxWidth: 36, // bar height
        stack: 'total',
        label: {show: true},
        emphasis: {disabled: true},
        itemStyle: {color: StatusService.getColor(status)},
        data: classes.map((classStatistics): BarDataItem | null => {
            const count = classStatistics.getSummarizedStatusCount(StatusService.getGroup(status));
            // return count > 0 ? count : null;    // avoids empty bars and unnecessary labels
            return count > 0
                ? {value: count, status}
                : null;   // avoids empty bars and unnecessary labels
        }),
    });

    const dataAvailable = classes.length > 0;
    const visibleClasses = classes.map(classStatistics =>
        classNameConverter(classStatistics.classIdentifier, ClassName.simpleName)
    );
    const series = statuses.map(createSeries);
    const values = visibleClasses.map((name, index) => ({
        name,
        value: series.reduce((count, statusSeries) => count + (statusSeries.data[index]?.value ?? 0), 0),
    }));
    const height = classes.length * 48 + 60;    // space per bar + offset for first bar
    const option = {
        tooltip: {
            trigger: 'item',
            // axisPointer: {type: 'shadow'},
            appendToBody: true,
            formatter: (params: CallbackDataParams) => {
                const item = params.data as BarDataItem;
                // const color = typeof params.color === "string" ? params.color : "transparent";
                return buildChartTooltip({
                    header: {
                        content: escapeHtml(params.name),
                        style: {
                            backgroundColor: reportTheme.palette.lightGrey.light,
                        },
                    },
                    body: {
                        content: `${buildTooltipStatusBadge(item.status)} ${params.value}`,
                    },
                });
            },
        },
        xAxis: {
            type: 'value',
        },
        yAxis: {
            type: 'category',
            inverse: true,      // failed on top
            data: visibleClasses,
            axisLabel: {
                show: dataAvailable,
                width: 400,
                overflow: 'truncate',
            },
            axisLine: {show: dataAvailable},
            axisTick: {show: dataAvailable},
        },
        grid: {
            outerBoundsMode: 'same',
            outerBoundsContain: 'axisLabel',
            show: false,
            top: 16,
            right: 24,
            bottom: 24,
            left: 16,
        },
        graphic: dataAvailable ? undefined : {
            type: 'text',
            left: 'center',
            top: 'middle',
            style: {
                text: 'There is no data for this filter.',
                fill: '#777',
            },
        },
        series,
    };

    const handleBarClick = useCallback((params: CallbackDataParams) => {
        if (params.seriesIndex === undefined) return;

        const classStatistics = classes[params.dataIndex];
        const status = statuses[params.seriesIndex];
        if (!classStatistics || status === undefined) return;

        // the "Passed" bar also counts recovered and repaired, which the tests view filters separately
        const statusKey = StatusService.getGroup(status)
            .filter(groupedStatus => classStatistics.getStatusCount(groupedStatus) > 0)
            .map(groupedStatus => StatusService.get(groupedStatus).key)
            .join("~");
        const className = classNameConverter(classStatistics.classIdentifier, ClassName.simpleName);

        navigate({
            pathname: "/Tests",
            search: createSearchParams({
                class: className,
                status: statusKey,
            }).toString(),
        });
    }, [classes, navigate, statuses]);

    return (
        <ReportCard
            testId={"test-classes-chart-card"}
            label="Test Classes"
            content={
                <Box
                    data-testid="test-classes-chart"
                    data-visible-classes={JSON.stringify(values)}
                    sx={{display: "flex", flex: 1, minHeight: 0, flexDirection: "column"}}
                >
                    <Echart option={option} height={height} onEvents={{click: handleBarClick}} notMerge={true} autoResize={true}/>
                </Box>
            }
        />
    );
};
export default DashboardClassesChartCard;
