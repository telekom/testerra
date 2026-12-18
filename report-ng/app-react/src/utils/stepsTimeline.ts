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

import type {TestStep} from "../model/report-model/framework_pb.ts";

export interface StepTimelineEntry {
    stepNumber: number;
    name: string;
    start: number;
    end: number;
    duration: number;
}

export interface StepsTimeline {
    start: number;
    end: number;
    entries: StepTimelineEntry[];
}

/**
 * A step starts with its first action and ends when the next step starts.
 * The last step ends with the method end time.
 */
export const buildStepsTimeline = (
    steps: TestStep[],
    methodStart?: number,
    methodEnd?: number,
): StepsTimeline | undefined => {
    if (steps.length === 0) {
        return undefined;
    }

    const lastActionTimestamp = steps
        .flatMap(step => step.actions ?? [])
        .map(action => action.timestamp ?? 0)
        .reduce((max, timestamp) => Math.max(max, timestamp), 0);

    const knownStarts = steps.map((step, index) => {
        const firstTimestamp = (step.actions ?? [])
            .map(action => action.timestamp ?? 0)
            .find(timestamp => timestamp > 0);
        return firstTimestamp ?? (index === 0 ? methodStart : undefined);
    });
    const lastKnownStart = knownStarts.reduce<number>((max, start) => Math.max(max, start ?? 0), 0);
    if (lastKnownStart === 0) {
        return undefined;
    }

    const timelineEnd = Math.max(methodEnd ?? lastActionTimestamp, lastActionTimestamp, lastKnownStart);

    // Steps without any timestamped action are zero-length and begin where the next step begins,
    // so the time is attributed to the preceding step that actually did something.
    const starts: number[] = new Array(steps.length);
    let nextStart = timelineEnd;
    for (let index = steps.length - 1; index >= 0; index--) {
        nextStart = knownStarts[index] ?? nextStart;
        starts[index] = nextStart;
    }
    starts.forEach((start, index) => {
        starts[index] = Math.max(start, starts[index - 1] ?? 0);
    });

    const timelineStart = starts[0];

    const entries = steps.map((step, index) => {
        const start = starts[index];
        const end = index < steps.length - 1 ? starts[index + 1] : timelineEnd;
        return {
            stepNumber: index + 1,
            name: step.name ?? "",
            start,
            end,
            duration: Math.max(end - start, 0),
        };
    });

    return {start: timelineStart, end: timelineEnd, entries};
};
