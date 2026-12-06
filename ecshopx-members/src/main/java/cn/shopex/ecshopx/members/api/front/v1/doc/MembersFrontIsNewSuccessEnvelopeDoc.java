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
 * 仅 OpenAPI 文档；H5 是否新会员成功信封（标准 ApiResult，front MembersController.isNewMember）。
 * 证据：getInfoByMobile 命中 → is_new=0；未命中/company_id ≤0/mobile 空或"0" → is_new=1。
 * data 恒 1 键 is_new（**Integer 0/1，非 Boolean**）。只读，无副作用；无业务失败分支。
 */
@Schema(name = "MembersFrontIsNewSuccessEnvelope")
public class MembersFrontIsNewSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "判定结果（恒 1 键）")
	public MembersFrontIsNewDataDoc data;

	@Schema(name = "MembersFrontIsNewData")
	public static class MembersFrontIsNewDataDoc {

		@Schema(description = "**Integer 0/1**：1=新会员（手机号未注册/参数缺失）；0=已注册", example = "1")
		public Integer is_new;
	}
}
