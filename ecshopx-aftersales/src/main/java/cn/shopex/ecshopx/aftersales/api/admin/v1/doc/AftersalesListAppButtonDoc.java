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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；app_info.buttons 元素（{@code AftersalesAdminAppInfoBuilder.buttonMaps}，type+name）。
 */
@Schema(name = "AftersalesListAppButton", description = "操作按钮（type + name）")
public class AftersalesListAppButtonDoc {

	@Schema(
			description = "按钮类型：mark 备注 / contact 联系客户 / check 处理售后 / confirm 确认收货",
			example = "check")
	public String type;

	@Schema(description = "按钮名称", example = "处理售后")
	public String name;
}