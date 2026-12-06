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
 * 仅 OpenAPI 文档；H5 修改地址成功信封（标准 ApiResult，front MembersController.updateAddress）。
 * 证据：updateAddress 事务回读 toAddressRowMap（17 键更新后行；lat/lng 重新地理编码）。
 * 失败一律 422（path/字段文案 + 未查询到更新数据），无软失败形态。
 */
@Schema(name = "MembersFrontAddressUpdateSuccessEnvelope")
public class MembersFrontAddressUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新后地址行（17 键）")
	public MembersFrontAddressRowDoc data;
}
