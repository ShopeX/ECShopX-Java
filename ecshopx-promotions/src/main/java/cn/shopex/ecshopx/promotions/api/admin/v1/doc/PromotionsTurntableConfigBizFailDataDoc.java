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


package cn.shopex.ecshopx.promotions.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；大转盘配置业务/参数失败 data（message + status_code 422，无 code 键）。
 * 注意：id 非数字/查无不报错（data=[]），仅缺失/空白/"0" 报错。
 */
@Schema(name = "PromotionsTurntableConfigBizFailData")
public class PromotionsTurntableConfigBizFailDataDoc {

	@Schema(description = "错误文案（本地化）：错误，id必传（id 缺失/空白/字符串 0；**负数与非数字不报错**：非数字 → data=[]，负数查无 → data=[]）",
			example = "错误，id必传")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
