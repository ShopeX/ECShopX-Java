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
 * 仅 OpenAPI 文档；会员端活动详情成功信封（标准 ApiResult）。
 * data 与团长详情同 getH5ActivityDetailMap（39 键上限，**schema 复用 chief 端 CommunityActivityDetailData**）；差异：controller 仅覆盖 distributor_id（活动 chief 首个绑定店铺），**不覆盖 is_activity_author（恒 service false）**。只读。
 */
@Schema(name = "CommunityMemberActivityDetailSuccessEnvelope")
public class CommunityMemberActivityDetailSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "详情（39 键上限；is_activity_author 恒 false；见 chief 端 CommunityActivityDetailData）")
	public cn.shopex.ecshopx.community.api.front.v1.chief.doc.CommunityActivityDetailDataDoc data;
}
