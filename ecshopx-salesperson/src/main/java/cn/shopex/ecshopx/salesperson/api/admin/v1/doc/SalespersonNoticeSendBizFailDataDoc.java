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


package cn.shopex.ecshopx.salesperson.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；发送导购员通知业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "SalespersonNoticeSendBizFailData")
public class SalespersonNoticeSendBizFailDataDoc {

	@Schema(description = "错误文案（硬编码）：您没有此操作的权限（店铺上下文守卫）/ 请选择通知（notice_id 缺失/空白/0/非数字）/"
			+ " 请选择店铺（distributor_id 缺省/非 all 字符串/空数组/元素非法/超 int 范围/序列化失败）",
			example = "请选择店铺")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
