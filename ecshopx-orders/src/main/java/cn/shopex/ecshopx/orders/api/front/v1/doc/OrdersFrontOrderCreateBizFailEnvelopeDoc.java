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

package cn.shopex.ecshopx.orders.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 创建订单支付业务失败信封（**HTTP 仍 200**，GlobalExceptionHandler DINGO resource 路径：
 * ResourceException → {"data":{message,status_code:422}}，无 code/msg 键；i18n 文案注明默认中文）。
 * 可证文案分两段：
 * 【创单段】与 getFreightFee 全部 422 文案相同（见 OrdersFrontFreightFeeBizFailEnvelope 证据链：无此类型订单！/
 * 非本店铺会员无法下单 / 企业id必填 / 用户id必填 / 请选择正确的配送方式 / 拼团id必填 / service 单品 5 条 /
 * 购物车为空 / 购物车商品为空 / itemCheck 11 条 / 店铺不存在或已失效 / 该门店不支持自提 / 购物车商品已变更 /
 * 该地区不进行配送 / 积分抵扣 6 条 / 拼团 12 条 / 员工购 9 条〔isCheck=true 时 extraTips 文案改抛错〕/ 会员卡 3 条）+
 * 收件人校验 7 条（请填写正确的收货人姓名/请填写联系方式/请填写正确的手机号/省/市/地区/详细地址）+
 * 详细地址不允许有表情符号 + 改价 2 条（运费不能为负/改价金额不能超过商品原价）+ 余额不足（deposit 创单校验）。
 * 【支付段】支付失败（prepare null/缓存解析失败/序列化失败/NATIVE code_url 空/hfpay 参数缺失）；
 * 积分不足（point 且 point_amount≤0）；余额不足，支付失败（deposit 消费）；
 * 不支持支付服务，请联系商家（wxpay/alipay/hfpay/adapay/bspay 配置缺失）；
 * 微信渠道 err_code_des/return_msg 原文（wxPayErrorMessage 透传）；支付宝渠道 sub_msg/msg 原文；
 * Adapay/BSPay SDK 错误原文（BadRequest → 嵌入 400）。
 * 注：pay_type=wxpaypos/alipaypos 本端点 data 不含 auth_code → 恒嵌入 400「缺少付款码」（付款码支付走 /wxapp/payment 端点）；
 * 支付宝无效付款码 sub_msg 原文分支本端点不可达。
 */
@Schema(
		name = "OrdersFrontOrderCreateBizFailEnvelope",
		description = "创建订单支付业务失败信封（HTTP 200，data.status_code=422）")
public class OrdersFrontOrderCreateBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public OrdersFrontOrderCreateBizFailDataDoc data;

	@Schema(name = "OrdersFrontOrderCreateBizFailData")
	public static class OrdersFrontOrderCreateBizFailDataDoc {

		@Schema(description = "错误文案（创单段/支付段，见类注释）", example = "支付失败")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}