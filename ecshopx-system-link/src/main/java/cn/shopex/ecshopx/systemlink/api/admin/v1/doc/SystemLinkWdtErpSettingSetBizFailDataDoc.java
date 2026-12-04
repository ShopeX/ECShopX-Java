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


package cn.shopex.ecshopx.systemlink.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；旺店通配置保存业务失败 data（message + status_code 422，无 code 键；HTTP 仍 200）。
 */
@Schema(name = "SystemLinkWdtErpSettingSetBizFailData")
public class SystemLinkWdtErpSettingSetBizFailDataDoc {

	@Schema(description = "错误文案：调用旺店通失败:{异常文案/fail_msg/invalid shop_id}（开启时远程调用失败或 shop_id 非数字）/店铺编码不存在（total_count=0/details 空/shop_id 缺失）/ 配置序列化失败（实际难以触发）",
			example = "店铺编码不存在")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
