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
 * 仅 OpenAPI 文档；修改卡券业务失败包装信封（**HTTP 仍 200**）。
 * 证据：ResourceException 不在专属 Advice 处理范围（仅 BadRequest），经 {@code GlobalExceptionHandler}
 * 类级 @DingoResponse(resource=DINGO) 分支 → {"data":{message,status_code:422}}（无嵌入码时缺省 422，无真实 422）。
 * 文案来源 {@code KaquanDiscountCardMessages}（更新路径可达）：该优惠券已失效 / 卡券类型错误 / 暂停的卡券不允许重新启用 /
 * 减少数量不可少于目前剩余优惠券 N / 指定会员只可扩大领用范围，不可缩小 / 锁定时间不能大于券使用时间 /
 * 修改卡券出错,有效期开始时间必须小于等于上次提交的开始时间 / 修改卡券出错,有效期结束时间必须大于等于上次提交的结束时间 /
 * 代金券减免金额必须小于最低消费金额 / 现金券减免金额必须小于最低消费金额 / 折扣券最低消费金额必须为数字 / 折扣券最高限额必须为数字 /
 * 折扣券最低消费金额必须大于等于0 / 折扣券最高限额必须大于最低消费金额 / 适用门店必填 / 适用店铺必填 /
 * 有效期结束时间必须大于今天 / 有效期结束时间不可小于等于开始时间 / 结束日期已过期，请重新确认 / 发放数量至少为1份 /
 * 优惠券规则ID重复 / 请选择主分类 / 请选择标签 / 请选择品牌 / 数据更新失败，请稍后重试 / 未查询到更新数据。
 * 不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "DiscountCardUpdateBizFailEnvelope",
		description = "业务失败包装信封（HTTP 200，data.status_code=422；全局 Dingo resource=DINGO）")
public class DiscountCardUpdateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public DiscountCardUpdateBizFailDataDoc data;

	@Schema(name = "DiscountCardUpdateBizFailData")
	public static class DiscountCardUpdateBizFailDataDoc {

		@Schema(
				description =
						"错误文案（KaquanDiscountCardMessages 更新路径可达文案，如：该优惠券已失效 / 发放数量至少为1份 / "
								+ "暂停的卡券不允许重新启用 / 减少数量不可少于目前剩余优惠券 N / 指定会员只可扩大领用范围，不可缩小 / "
								+ "锁定时间不能大于券使用时间 / 优惠券规则ID重复 / 数据更新失败，请稍后重试 / 未查询到更新数据 等）",
				example = "该优惠券已失效")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}