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

import {useOutletContext} from "react-router-dom";
import {Stack, useTheme} from "@mui/material";
import type {MethodDetails} from "../../model/MethodDetails.ts";
import NoResultsCard from "../../widgets/NoResultsCard.tsx";
import StepsGraphCard from "./StepsGraphCard.tsx";
import StepsViewCard from "./StepsViewCard.tsx";

const StepsTab = () => {
    const methodDetail = useOutletContext<MethodDetails | undefined>();
    const theme = useTheme();

    if (!methodDetail) {
        return <NoResultsCard title="No method selected"/>;
    }

    if ((methodDetail.methodContext.testSteps ?? []).length === 0) {
        return <NoResultsCard title="No steps found for this method"/>;
    }

    return (
        <Stack spacing={2}>
            <StepsGraphCard methodDetail={methodDetail} sx={theme.mixins.cardHeight(2)}/>
            <StepsViewCard methodDetail={methodDetail}/>
        </Stack>
    );
};
export default StepsTab;
