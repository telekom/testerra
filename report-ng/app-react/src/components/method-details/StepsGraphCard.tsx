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

import {useMemo} from "react";
import {Box, Stack, Typography, useTheme} from "@mui/material";
import type {SxProps, Theme} from "@mui/material/styles";
import type {EChartsOption} from "echarts-for-react";
import type {CustomSeriesRenderItem, TooltipComponentFormatterCallbackParams} from "echarts";
import type {MethodDetails} from "../../model/MethodDetails.ts";
import Echart from "../../widgets/Echart.tsx";
import ReportCard from "../../widgets/ReportCard.tsx";
import {formatDate} from "../../utils/dateFormatter.ts";
import {formatDuration} from "../../utils/durationFormatter.ts";
import {buildChartTooltip} from "../../utils/chartTooltip.ts";
import {escapeHtml} from "../../utils/escapeHtml.ts";
import {buildStepsTimeline} from "../../utils/stepsTimeline.ts";
import {reportTheme} from "../../layout/reportTheme.tsx";

interface StepsGraphCardProps {
    methodDetail: MethodDetails;
    sx?: SxProps<Theme>;
}

const BAR_HEIGHT = 28;
const MIN_BAR_WIDTH = 4;
const BAR_GAP = 4;
const MIN_STEP_SHARE = 0.04;
const BAR_TEXT_PADDING = 6;
const MIN_TEXT_WIDTH = 20;

const StepsGraphCard = ({methodDetail, sx}: StepsGraphCardProps) => {
    const theme = useTheme();
    const barFillColor = theme.custom.chart.blue.light;

    const timeline = useMemo(() => buildStepsTimeline(
        methodDetail.methodContext.testSteps ?? [],
        methodDetail.methodContext.contextValues?.startTime,
        methodDetail.methodContext.contextValues?.endTime,
    ), [methodDetail]);

    const option: EChartsOption | undefined = useMemo(() => {
        if (!timeline) {
            return undefined;
        }
        const origin = timeline.start;
        // Very short steps get a minimum display width, so the time axis is stretched piecewise (not exactly proportional to time)
        const minDisplayDuration = (timeline.end - origin) * MIN_STEP_SHARE;
        let displayPosition = 0;
        const data = timeline.entries.map(entry => {
            const displayStart = displayPosition;
            displayPosition += Math.max(entry.duration, minDisplayDuration);
            return {
                value: [displayStart, displayPosition, 0],
                entry,
            };
        });
        const displayTotal = displayPosition;

        // Maps a position on the stretched display axis back to the real elapsed time
        const displayToDuration = (displayValue: number) => {
            const item = data.find(({value}) => displayValue <= value[1]) ?? data[data.length - 1];
            const displayWidth = item.value[1] - item.value[0];
            const ratio = displayWidth > 0 ? Math.min(Math.max((displayValue - item.value[0]) / displayWidth, 0), 1) : 0;
            return item.entry.start - origin + ratio * item.entry.duration;
        };

        const renderItem: CustomSeriesRenderItem = (params, api) => {
            const start = api.coord([api.value(0), 0]);
            const end = api.coord([api.value(1), 0]);
            const width = Math.max(end[0] - start[0] - BAR_GAP, MIN_BAR_WIDTH);
            const x = start[0];
            const y = start[1] - BAR_HEIGHT / 2;
            const entry = timeline.entries[params.dataIndex];
            const name = entry ? `${entry.stepNumber} ${entry.name}` : "";
            const textWidth = width - 2 * BAR_TEXT_PADDING;
            return {
                type: "group" as const,
                children: [
                    {
                        type: "rect" as const,
                        shape: {x, y, width, height: BAR_HEIGHT},
                        style: {fill: barFillColor, stroke: "transparent", lineWidth: 1},
                    },
                    ...(textWidth > MIN_TEXT_WIDTH ? [{
                        type: "text" as const,
                        style: {
                            text: name,
                            x: x + BAR_TEXT_PADDING,
                            y: y + BAR_HEIGHT / 2,
                            width: textWidth,
                            overflow: "truncate" as const,
                            verticalAlign: "middle" as const,
                            fill: theme.palette.text.primary,
                            fontSize: 12,
                        },
                        silent: true,
                    }] : []),
                ],
            };
        };

        return {
            grid: {
                top: "20%",
                bottom: "20%",
                left: "0%",
                right: "2%",
                containLabel: true
            },
            tooltip: {
                trigger: "item",
                appendToBody: true,
                confine: false,
                formatter: (params: TooltipComponentFormatterCallbackParams) => {
                    const point = Array.isArray(params) ? params[0] : params;
                    const entry = point ? data[point.dataIndex]?.entry : undefined;
                    if (!entry) {
                        return "";
                    }
                    const itemStyle = "display:grid;grid-template-columns:8ch auto;column-gap:8px;align-items:center;margin:2px 0;";
                    return buildChartTooltip({
                        header: {
                            content: `${entry.stepNumber} ${escapeHtml(entry.name)}`,
                            style: {backgroundColor: reportTheme.palette.lightGrey.light},
                        },
                        body: {
                            content: [
                                `<li style="${itemStyle}"><span>Duration</span><span>${formatDuration(entry.duration)}</span></li>`,
                                `<li style="${itemStyle}"><span>Started</span><span>${formatDate(entry.start, "long")}</span></li>`,
                                `<li style="${itemStyle}"><span>Ended</span><span>${formatDate(entry.end, "long")}</span></li>`,
                            ],
                        },
                    });
                },
            },
            xAxis: {
                type: "value",
                min: 0,
                max: displayTotal,
                axisLine: {show: false},
                axisTick: {show: false},
                axisLabel: {
                    formatter: (value: number) => formatDuration(Math.round(displayToDuration(value))),
                    alignMaxLabel: "right",
                },
                splitLine: {show: false},
            },
            yAxis: {type: "value", min: -1, max: 1, show: false},
            series: [
                {
                    type: "custom",
                    renderItem,
                    data,
                    encode: {x: [0, 1], y: 2},
                    cursor: "default",
                },
            ],
        };
    }, [timeline, barFillColor, theme.palette.text.primary]);

    return (
        <ReportCard
            label={null}
            testId="steps-graph-card"
            sxCard={sx}
            content={option ? (
                // zrender sets the pointer cursor on hovered shapes, custom series elements offer no option to change it
                <Box sx={{flex: 1, minHeight: 0, display: "flex", flexDirection: "column", "& *": {cursor: "default !important"}}}>
                    <Echart option={option} notMerge autoResize/>
                </Box>
            ) : (
                <Stack sx={{height: "100%", alignItems: "center", justifyContent: "center"}}>
                    <Typography>No step timing available</Typography>
                </Stack>
            )}
        />
    );
};

export default StepsGraphCard;
