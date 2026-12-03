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
 * 仅 OpenAPI 文档；更新限购数量业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsLimitItemUpdateBizFailData")
public class PromotionsLimitItemUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：未查询到更新数据（path limitId 空白/非数字/≤0、四键查无、UPDATE 0 行、重查消失）/"
							+ " 限购数量不能为空 / 商品ID不能为空 / 店铺ID不能为空 / 限购数量格式错误（＜1/非整数）/"
							+ " 商品ID必须为大于等于1的整数 / 店铺ID必须为大于等于1的整数 / 其他未分类异常 → 原始异常 message（兜底）",
			example = "限购数量格式错误")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}