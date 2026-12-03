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
 * 仅 OpenAPI 文档；更新助力业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}（fieldErrors 不透出）。
 * 文案族（本地化）：请求体不能为空 / 助力活动 id 必填 / 活动id格式不正确（含负数）/ 12 项参数必填与格式文案（见 BodyDoc）/
 * 助力开始/结束时间必填 / 活动时间格式不正确 / 结束时间要大于开始时间 / 底价三文案 / 原价和底价之间的差价要大于￥1 /
 * 助力人数三文案 / 跨促销冲突（同时段同商品/秒杀/限购/组合等动态文案）/ 该商品为赠品，请检查后再提交！/
 * 助力活动已经有用户发起，不能编辑！/ bargain_id={id}的砍价活动不存在（查无/UPDATE 0 行/回读 null）/
 * 助力活动已经结束，不能编辑！/ 数据序列化失败。
 */
@Schema(name = "PromotionsBargainUpdateBizFailEnvelope")
public class PromotionsBargainUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsBargainUpdateBizFailDataDoc data;

}
