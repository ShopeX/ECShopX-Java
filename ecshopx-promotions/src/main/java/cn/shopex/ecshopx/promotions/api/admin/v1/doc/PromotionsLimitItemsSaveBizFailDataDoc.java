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
 * 仅 OpenAPI 文档；保存限购商品业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsLimitItemsSaveBizFailData")
public class PromotionsLimitItemsSaveBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化/硬编码）：活动ID不能为空 / 限购数量数据不能为空 / 限购数量解析错误！ / 总数必须大于等于1 / 页码必须大于等于1 /"
							+ " 分页大小必须大于等于1 / 未查询到更新数据（查无/UPDATE≠1 行）/ 一次最多导入300个店铺（去重店铺码>300）/ 活动时间必填（活动起止 null）/"
							+ " 其他未分类异常 → 原始异常 message（兜底）",
			example = "一次最多导入300个店铺")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}