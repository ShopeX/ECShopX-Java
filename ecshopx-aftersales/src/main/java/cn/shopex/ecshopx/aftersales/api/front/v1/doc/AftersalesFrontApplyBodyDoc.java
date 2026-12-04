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
 * 仅 OpenAPI 文档；订单售后申请请求体（@FlexibleBody(required=false)：query/form 折叠 + body putAll；**15 键白名单外键被忽略**；非法 JSON 不报错 → null）。
 * 必填矩阵（全角逗号拼接 422）：order_id / detail / aftersales_type / reason；company_id、user_id 来自 JWT（缺失 → 422 企业id必填/会员id必填）。
 * **self_delivery_operator_id truthy（非 0/非 false）→ 该值被 JWT user_id 覆盖写入自配送员字段，且 user_id 取 body（必填严格 long）**；否则 user_id 恒 JWT。
 * return_type=offline（忽略大小写）→ aftersales_address_id/contact/mobile 必填（422 请选择退货门店/请填写联系人姓名/请填写联系人手机号码）+ 非 platform 模式须开启到店退货（422 未开启到店退货）。
 * detail：数组或 JSON 字符串（解析失败/非数组/空 → 422 请提交审核售后的商品）；元素仅 id/num 被读取。
 */
@Schema(name = "AftersalesFrontApplyBody")
public class AftersalesFrontApplyBodyDoc {

	@Schema(description = "订单号（必填；关联不存在 → 422 订单号为{id}的订单不存在；非 normal → 422 实体类订单才能申请售后！）", requiredMode = Schema.RequiredMode.REQUIRED, example = "202601010001")
	public Object order_id;

	@Schema(description = "售后类型（必填；ONLY_REFUND/REFUND_GOODS/EXCHANGING_GOODS；REFUND_GOODS 强制 goods_returned=false）", requiredMode = Schema.RequiredMode.REQUIRED, example = "ONLY_REFUND")
	public String aftersales_type;

	@Schema(description = "售后明细（必填；数组或 JSON 字符串；元素 {id,num}）", requiredMode = Schema.RequiredMode.REQUIRED, example = "[{\"id\":1,\"num\":1}]")
	public Object detail;

	@Schema(description = "售后原因（必填）", requiredMode = Schema.RequiredMode.REQUIRED, example = "不想要了")
	public String reason;

	@Schema(description = "申请描述（可选；null 保留 null）")
	public String description;

	@Schema(description = "图片凭证（可选；透传）")
	public Object evidence_pic;

	@Schema(description = "退款金额（可选；字符串原样传入金额校验；超剩余 → 422 售后申请金额不能超过剩余金额! {a} > {b}）", example = "100")
	public Object refund_fee;

	@Schema(description = "退款积分（可选；超剩余 → 422 售后申请积分不能超过剩余积分! {a} > {b}）", example = "0")
	public Object refund_point;

	@Schema(description = "退运费（可选 int；REFUND_GOODS/EXCHANGING_GOODS 且 >0 时须整单最后一次售后（否则 422 部分退不支持退运费）+ 已付运费（422 订单未付运费/订单未付积分运费）+ 不超剩余（422 申请退款运费不能超出支付运费/申请退款积分运费不能超出支付积分运费））", example = "0")
	public Object freight;

	@Schema(description = "退货方式（logistics 缺省 / offline 到店退；offline 触发门店三必填与开关校验）", example = "logistics")
	public String return_type;

	@Schema(description = "退货门店地址 id（offline 必填；无效 → 422 请选择正确的退货门店）", example = "1")
	public Object aftersales_address_id;

	@Schema(description = "联系人（offline 必填）", example = "张三")
	public String contact;

	@Schema(description = "联系人手机号（offline 必填）", example = "13800138000")
	public String mobile;

	@Schema(description = "自配送员标记（truthy → 自配送员=JWT user_id，user_id 改取 body 必填；否则忽略）", example = "0")
	public Object self_delivery_operator_id;

	@Schema(description = "会员 id（**仅 self_delivery_operator_id truthy 时读取且必填严格 long**；否则恒被 JWT user_id 覆盖）", example = "1001")
	public Object user_id;
}
