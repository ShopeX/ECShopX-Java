/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.members.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 更新会员成功 data（更新后完整会员行）。
 * allOf 复用 MembersFrontMemberInfoData（基础键+字段配置），**另含 region_mobile**（更新端 getMemberInfo 未移除，区别 GET 详情端）；
 * 无 GET 详情端富化键（gradeInfo/nextGradeInfo/totalConsumption/nickname/open_id/is_employee/is_relative）；未脱敏。
 */
@Schema(name = "MembersFrontMemberUpdateData", description = "更新后会员行（含 region_mobile）",
		allOf = {MembersFrontMemberInfoDataDoc.class})
public class MembersFrontMemberUpdateDataDoc {

	@Schema(description = "带区号手机号（更新端保留，未脱敏）", nullable = true)
	public String region_mobile;
}
