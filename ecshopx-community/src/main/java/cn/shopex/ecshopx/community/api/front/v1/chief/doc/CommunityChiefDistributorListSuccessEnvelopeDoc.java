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


package cn.shopex.ecshopx.community.api.front.v1.chief.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；团长店铺列表成功信封（标准 ApiResult；**data 直接为店铺行数组**）。
 * 行=formatted 店铺行 79 键（见 CommunityChiefDistributorRow）；绑定含 0 → 末尾追加 {distributor_id:0,name:平台自营} 2 键行；无绑定 → []。
 * 守卫：会员非团长 → 422 当前用户不是团长（**Resource 422，非其他端点的 Forbidden 403**）。手机号解析失败 → 嵌入 400 手机号不能为空（controller 捕获转 Unauthorized 后为 401——见描述）。只读。
 */
@Schema(name = "CommunityChiefDistributorListSuccessEnvelope")
public class CommunityChiefDistributorListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "店铺行数组（79 键 formatted 行或平台自营 2 键行；见 CommunityChiefDistributorRow）")
	public java.util.List<Object> data;
}
