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
 * 仅 OpenAPI 文档；创建自动化营销业务失败信封（HTTP 仍 200）：类级 DINGO_422 → {"data":{message,status_code:422}}。
 * 文案（MessageSource 本地化）：请求体不能为空 / 活动名称不能超过20个字 / 请填写活动时间 / 活动时间格式不正确 / 请选择有效的时间 /
 * 请选择正确的营销活动 / 当前营销活动不可再添加 / 请进行优惠设置 / 优惠券档位格式不正确 / 商品档位格式不正确 /
 * 最多选择10张优惠券 / 最多选择10件商品 / 触发条件须为 JSON 对象 / 请选择赠送方式 / 请选择具体赠送的日期 / 活动创建后读取失败。
 */
@Schema(name = "PromotionsAutomationCreateBizFailEnvelope")
public class PromotionsAutomationCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情", example = "")
	public PromotionsAutomationCreateBizFailDataDoc data;

}
