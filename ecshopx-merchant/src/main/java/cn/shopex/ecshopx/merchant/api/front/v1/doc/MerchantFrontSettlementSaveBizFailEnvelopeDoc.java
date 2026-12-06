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

package cn.shopex.ecshopx.merchant.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；H5 保存商户入驻信息业务失败信封（**HTTP 仍 200**，类级 DINGO → {"data":{message,status_code:422}}）。
 * 文案族（证据 Validator/SaveService/DuplicateCheck/占用 port/类目 port/进度 service/会员申请 resolve）：
 * 步骤：入驻信息填写步骤错误（step 非 1/2/3 或超进度）；未查询到相关数据（申请行缺失/更新 0 行）；
 * 入驻申请已经审核通过，不能再修改；该平台现不支持商户入驻，请核实后再试；获取账号信息失败；
 * step1：商户类目必填/商户类目级别不正确/商户类目格式不正确/请选择管理分类下的商户类目/入驻类型必填/入驻类型错误，请确认后重新提交；
 * step2：营业执照注册地址必填/法定代表人必填/商户名称必填/统一社会信用代码必须是18位/联系人姓名必填/联系人手机号必填/
 * 请填写正确的手机号码/身份证号码必须是18位/营业执照必填/手持身份证正面必填/手持身份证反面必填/银行账户类型必填/
 * 结算银行账号必填/开户银行必填/银行预留手机号必填/银行预留手机号格式不正确，请确认后再重试/
 * 统一社会信用代码已存在，请检查后再重新提交/账号的手机号已经存在，请确认后再重试/该手机号已被使用；
 * step3：请确认提交审核；会员通道：平台不支持商户入驻/提交失败，请重试。
 */
@Schema(
		name = "MerchantFrontSettlementSaveBizFailEnvelope",
		description = "保存入驻信息业务失败信封（HTTP 200，data.status_code=422）")
public class MerchantFrontSettlementSaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public MerchantFrontSettlementSaveBizFailDataDoc data;

	@Schema(name = "MerchantFrontSettlementSaveBizFailData")
	public static class MerchantFrontSettlementSaveBizFailDataDoc {

		@Schema(description = "错误文案（按 step 分支，穷尽列举见类注释）", example = "入驻信息填写步骤错误")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}
