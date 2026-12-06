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
 * 仅 OpenAPI 文档；H5 更新会员失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据：空 body（脱敏剔除后）→「请填写数据!」；members_info 回读缺失 →「未查询到更新数据」；
 * 字段配置 lazy 校验 → alert_required_message（缺省 请填写该字段）/alert_validate_message（缺省 格式不正确）——**文案公司可配**。
 * 开放平台/数云/CRM 第三方 Resource 原文透传。
 */
@Schema(name = "MembersFrontMemberUpdateBizFailEnvelope", description = "更新会员失败（HTTP 200，data.status_code=422）")
public class MembersFrontMemberUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontMemberUpdateBizFailDataDoc data;

	@Schema(name = "MembersFrontMemberUpdateBizFailData")
	public static class MembersFrontMemberUpdateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释；字段校验文案可配）", example = "请填写数据!")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
