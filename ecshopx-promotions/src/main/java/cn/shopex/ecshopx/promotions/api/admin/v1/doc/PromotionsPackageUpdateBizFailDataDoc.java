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
 * 仅 OpenAPI 文档；更新组合商品业务/参数失败 data（message + status_code 422，无 code 键）。
 */
@Schema(name = "PromotionsPackageUpdateBizFailData")
public class PromotionsPackageUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：请填写组合名称 / 组合名称不能超过50个字 / 活动主商品必填（main_item/main_items 缺失或行非法）/"
							+ " 活动主商品价格必填 / 请添加活动商品（items 空）/ 商品SKU不能为空 / 请填写组合价 / 组合商品不能包含主商品 /"
							+ " 请选择适用会员（valid_grade 空/非数组形）/ 使用平台必选 / 使用平台参数不正确 / 活动时间必填 / 开始时间不能大于结束时间 /"
							+ " 部分商品SKU不存在 / 普通商品与跨境商品不能组合 / 主商品SKU不存在或无效 / 组合活动ID无效（path 非正整数）/"
							+ " 未查询到更新数据（UPDATE 0 行）/ 组合商品最多关联10个商品（去重货品>10）/ 处方药不能参加组合促销 /"
							+ " 跨活动冲突（硬编码中文）：相同时间内已经存在团购活动 / 相同时间内已经存在限时秒杀：{名称} / 相同时间内已经存在助力砍价活动 /"
							+ " 相同时间内不能重复商品限购活动:{名称} / 相同时间内已经存在组合商品促销 / 在相同时段内，同一个商品只能参加一个活动",
			example = "组合商品不能包含主商品")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}