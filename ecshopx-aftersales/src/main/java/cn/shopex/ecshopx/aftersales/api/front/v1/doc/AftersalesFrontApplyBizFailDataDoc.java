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


package cn.shopex.ecshopx.aftersales.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后申请业务失败 data（message + status_code 422；HTTP 仍 200）。
 * 文案来自申请矩阵（全角逗号拼接）与 checkApply/handle 消息表（i18n key aftersales.apply.*，缺省中文）：
 * 订单号必填,必须为整数 / 售后商品明细必填 / 企业id必填 / 会员id必填 / 售后类型必选 / 售后原因必选 / 请选择退货门店 / 请填写联系人姓名 / 请填写联系人手机号码 / 未开启到店退货 / 订单号为{id}的订单不存在 / 实体类订单才能申请售后！ / 请提交审核售后的商品 / 系统无此订单，无法申请售后 / 无有效支付交易单，无法申请售后 / 该订单不能申请售后（NOTPAY/CANCEL）/ 该订单已超过售后申请时效（DONE 且过 auto_close 时间）/ 售后理由必选 / 申请售后商品的订单不存在 / {商品名} 售后的商品数量必须大于0 / 请先核销订单（ziti 未 DONE）/ {商品名} 未发货，不能申请退换货 / {商品名} 剩余可申请售后的数量为{n} / 订单商品不存在 / 部分退不支持退运费 / 订单未付运费 / 申请退款运费不能超出支付运费 / 订单未付积分运费 / 申请退款积分运费不能超出支付积分运费 / 申请售后单数据异常 / 售后申请金额不能超过剩余金额! {a} > {b} / 售后申请积分不能超过剩余积分! {a} > {b} / 该订单不支持到店退货 / 请选择正确的退货门店 / 售后单数据异常。
 */
@Schema(name = "AftersalesFrontApplyBizFailData")
public class AftersalesFrontApplyBizFailDataDoc {

	@Schema(description = "错误文案（矩阵拼接或消息表文案，见类注释全集）", example = "示例商品 剩余可申请售后的数量为0")
	public String message;

	@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
	public Integer status_code;
}
