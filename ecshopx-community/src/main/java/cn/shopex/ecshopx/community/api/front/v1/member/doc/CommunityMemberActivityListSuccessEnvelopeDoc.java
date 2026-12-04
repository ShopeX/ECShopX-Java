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


package cn.shopex.ecshopx.community.api.front.v1.member.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；会员端活动列表成功信封（标准 ApiResult）。
 * 行结构与团长列表完全同源（buildActivityListPayload：行 34 键上限，items 96 键/ziti 22 键，**schema 复用 chief 端 CommunityActivityListRow**）。
 * 过滤：company_id + 可选 JWT chief_id（>0 才过滤，**不要求团长身份**）+ tab_status（all/waiting/end/running，未知归 all；all/未知 → status IN public/success/fail）+ activity_name contains LIKE。只读。
 */
@Schema(name = "CommunityMemberActivityListSuccessEnvelope")
public class CommunityMemberActivityListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 2 键）")
	public CommunityMemberActivityListDataDoc data;
}
