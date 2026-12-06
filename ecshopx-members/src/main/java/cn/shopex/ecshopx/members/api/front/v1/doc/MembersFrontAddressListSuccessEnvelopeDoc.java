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
 * 仅 OpenAPI 文档；H5 地址列表成功信封（标准 ApiResult，front MembersController.getAddressList）。
 * 证据：getAddressList → memberAddressListService.getAddressList → ApiResult.ok；data 恒 {total_count,list}。
 * **查询恒限登录者本人**（resolveFilterUserIdForAddressList 恒返回 claims.user_id；buy_user_id 指向他人 → 嵌入 422）。
 * 只读事务；副作用仅非数字 lat/lng 行入队异步地理编码重算（不阻塞响应）。
 */
@Schema(name = "MembersFrontAddressListSuccessEnvelope")
public class MembersFrontAddressListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页数据（total_count + list 17 键行）")
	public MembersFrontAddressListDataDoc data;
}