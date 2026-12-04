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
 * 仅 OpenAPI 文档；修改秒杀业务/参数失败 data（message + status_code 422，无 code 键）。
 * 创建全部校验文案复用（normalizeItemsJson/validateSeckillItemsForAdminWrite/三时间/名称/金额/有效期/跨活动冲突），
 * 另有 seckill_id 必填、查无/UPDATE 0 行/重查消失、normal 非 waiting 不可编辑。
 */
@Schema(name = "PromotionsSeckillUpdateBizFailData")
public class PromotionsSeckillUpdateBizFailDataDoc {

	@Schema(
			description =
					"错误文案（本地化）：秒杀活动 ID 必填（缺失/非正整数）/ 未查询到更新数据（按 ID 查无 / UPDATE 0 行 / 提交后重查消失）/"
							+ " 当前活动不可编辑（**仅 normal**：计算状态非 waiting；limited_time_sale 无状态限制）/"
							+ " 商品列表格式错误 / 活动名称必填 / 请绑定商品 / 金额位数不能超过13位 / 发布时间不能晚于开始时间 /"
							+ " 开始时间须早于结束时间 / 有效期须大于1分钟 / 商品id参数缺失 / 商品标题参数缺失 / 商品活动价格参数缺失 / 商品活动库存参数缺失 /"
							+ " 商品「{标题}」秒杀库存须大于0（normal）/ 商品「{标题}」秒杀价格须大于0 / 商品「{标题}」限购数量须大于0 /"
							+ " 存在赠品SKU，不可参加秒杀活动 / 活动时间必填・活动时间格式不正确（复用 groups 文案）/"
							+ " member_tag_ids 格式错误・标签不存在或不可用（硬编码）/"
							+ " 跨活动冲突（硬编码，校验排除自身 seckill_id）：相同时间内已经存在团购活动 / 相同时间内已经存在限时秒杀：{名称} / 相同时间内已经存在限时特惠：{名称} /"
							+ " 相同时间内已经存在助力砍价活动 / 相同时间内不能重复商品限购活动:{名称} / 相同时间内已经存在组合商品促销",
			example = "当前活动不可编辑")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
