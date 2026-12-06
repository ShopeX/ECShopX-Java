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
 * 仅 OpenAPI 文档；H5 添加地址失败包装信封（**HTTP 仍 200**，类级 @DingoResponse(resource=DINGO) → 嵌入 422，无 code 键）。
 * 证据固定文案：请填写正确的收货人姓名 / 请填写正确的手机号 / 请填写正确的省份 / 请填写正确的城市 / 请填写正确的区/县 /
 * 请填写正确的详细地址 / 默认地址开启错误 / 最多添加20个地址 / 未查询到更新数据 / 无权访问该数据（promoter/buy 校验）。
 */
@Schema(name = "MembersFrontAddressCreateBizFailEnvelope", description = "添加地址失败（HTTP 200，data.status_code=422）")
public class MembersFrontAddressCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MembersFrontAddressCreateBizFailDataDoc data;

	@Schema(name = "MembersFrontAddressCreateBizFailData")
	public static class MembersFrontAddressCreateBizFailDataDoc {

		@Schema(description = "错误文案（见类注释列举）", example = "最多添加20个地址")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
