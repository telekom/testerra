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

import {Stack, Typography} from "@mui/material";
import type {SxProps, Theme} from "@mui/material/styles";
import type {MethodDetails} from "../../model/MethodDetails.ts";
import ReportCard from "../../widgets/ReportCard.tsx";

interface StepsGraphCardProps {
    methodDetail: MethodDetails;
    sx?: SxProps<Theme>;
}

// Placeholder: the graph is added in a follow-up step.
const StepsGraphCard = ({sx}: StepsGraphCardProps) => {
    return (
        <ReportCard
            label={null}
            testId="steps-graph-card"
            sxCard={sx}
            content={
                <Stack sx={{height: "100%", alignItems: "center", justifyContent: "center"}}>
                    <Typography color="text.secondary">Steps graph coming soon</Typography>
                </Stack>
            }
        />
    );
};

export default StepsGraphCard;
