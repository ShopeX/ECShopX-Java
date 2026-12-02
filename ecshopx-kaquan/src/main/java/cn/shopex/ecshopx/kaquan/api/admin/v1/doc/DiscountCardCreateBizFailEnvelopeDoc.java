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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加优惠券校验/业务失败包装信封（**HTTP 仍 200**）。
 * 证据：创建路径全部校验与业务失败均为 ResourceException（{@code DiscountCardActionValidationService} /
 * {@code DiscountCardDoParamsService} / {@code DiscountStandardCardSetParamsService} /
 * {@code DiscountCardCodeUniquenessService} / 两个 CreateService），无 BadRequest 路径，故**无 errors 键**；
 * 经 {@code GlobalExceptionHandler} 类级 @DingoResponse(resource=DINGO) 分支 → {"data":{message,status_code:422}}
 * （无嵌入码时缺省 422，无真实 422）。文案来源 {@code KaquanDiscountCardMessages}（创建路径可达）：
 * 请填写卡券类型 / 请填写卡券标题 / 请填写卡券颜色 / 请填写卡券使用说明 / 填写的卡券数量范围超出范围 /
 * 请填写卡券开始时间 / 请填写卡券日期类型 / 起用金额只能填写数字 / 减免金额只能填写数字 / 折扣只能填写数字 /
 * 添加卡券出错,有效期数据填写有误,请仔细检查 / 添加卡券出错, 活动类型错误 / 添加卡券出错. /
 * 锁定时间不能大于券使用时间 / 代金券减免金额必须小于最低消费金额 / 现金券减免金额必须小于最低消费金额 /
 * 折扣券最低消费金额必须为数字 / 折扣券最高限额必须为数字 / 折扣券最低消费金额必须大于等于0 / 折扣券最高限额必须大于最低消费金额 /
 * 适用门店必填 / 适用店铺必填 / 有效期结束时间必须大于今天 / 有效期结束时间不可小于等于开始时间 / 结束日期已过期，请重新确认 /
 * 发放数量至少为1份 / 优惠券规则ID重复 / 请选择主分类 / 请选择标签 / 请选择品牌 / 数据创建失败，请稍后重试。
 */
@Schema(
		name = "DiscountCardCreateBizFailEnvelope",
		description = "校验/业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO；无 errors 键）")
public class DiscountCardCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DiscountCardCreateBizFailDataDoc data;

	@Schema(name = "DiscountCardCreateBizFailData")
	public static class DiscountCardCreateBizFailDataDoc {

		@Schema(
				description =
						"错误文案（KaquanDiscountCardMessages 创建路径可达文案，如：请填写卡券标题 / 填写的卡券数量范围超出范围 / "
								+ "添加卡券出错,有效期数据填写有误,请仔细检查 / 添加卡券出错, 活动类型错误 / 添加卡券出错. / "
								+ "锁定时间不能大于券使用时间 / 优惠券规则ID重复 / 数据创建失败，请稍后重试 等）",
				example = "请填写卡券标题")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}