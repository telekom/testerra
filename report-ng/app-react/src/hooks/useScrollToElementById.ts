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

import {useEffect} from "react";

export const useScrollToElementById = (elementId?: string | null, readyKey?: unknown) => {
    useEffect(() => {
        if (!elementId) {
            return;
        }

        const timeoutId = window.setTimeout(() => {
            const element = document.getElementById(elementId);
            element?.scrollIntoView();
            // Moves keyboard and screen reader users along; no-op for elements without tabindex
            element?.focus({preventScroll: true});
        }, 0);

        return () => window.clearTimeout(timeoutId);
    }, [elementId, readyKey]);
};
