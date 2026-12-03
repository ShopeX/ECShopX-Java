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
 * 仅 OpenAPI 文档；删除助力业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * **fieldErrors 不透出**（GlobalExceptionHandler.handleBadRequestByAnnotation 不展开 errors；本控制器无局部 @ExceptionHandler）。
 * 文案（MessageSource 本地化）：助力活动 id 必填（路径空白）/ 活动id格式不正确（非数字）/ 删除助力活动出错.（<1）/
 * bargain_id={id}的砍价活动不存在（selectById 查无）/ 删除助力活动信息有误.（company 不符）/
 * 助力活动已经有用户发起，不能删除.（user_bargains COUNT>0）/ bargain_id={id}的助力活动不存在（deleteById 0 行）。
 */
@Schema(name = "PromotionsBargainDeleteBizFailEnvelope")
public class PromotionsBargainDeleteBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsBargainDeleteBizFailDataDoc data;

}
