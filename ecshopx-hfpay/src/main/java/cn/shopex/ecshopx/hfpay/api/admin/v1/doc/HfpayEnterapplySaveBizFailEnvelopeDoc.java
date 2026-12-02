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

package cn.shopex.ecshopx.hfpay.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存入驻信息业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：缺少必填参数: distributor_id / 未知的入驻类型（BadRequest）；
 * 条件必填校验（checkCorp/checkSolo/checkUser）：企业证照类型必填・不正确 / 企业名称必填 / 营业执照注册号必填 /
 * 组织机构代码必填 / 税务登记证号必填 / 统一社会信用代码必填 / 证照起始・结束日期必填 / 控股股东姓名・证件类型・证件号必填 /
 * 法人姓名・证件类型・证件号码・起始日期必填（结束日期缺失文案原文亦为「法人证件起始日期必填」）/ 法人手机号码必填 /
 * 企业联系人姓名必填 / 联系人手机号・邮箱必填 / 开户银行账户名・开户银行・开户银行账号・省份・地区必填 /
 * 企业开户银行的支行名称 / 个体户名称・经营地址・注册地址・固定电话必填 / 经营范围必填 / 职业必填 /
 * 用户姓名・证件类型・身份证号・手机号必填 / 银行卡号必填；
 * 该状态下不允许编辑（已有行 status=2/3）；未查询到更新数据（行 ID 非法/更新行不存在）；保存数据失败（序列化/重查失败）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayEnterapplySaveBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayEnterapplySaveBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayEnterapplySaveBizFailDataDoc data;

	@Schema(name = "HfpayEnterapplySaveBizFailData")
	public static class HfpayEnterapplySaveBizFailDataDoc {

		@Schema(
				description =
						"错误文案：缺少必填参数: distributor_id / 未知的入驻类型 / 该状态下不允许编辑 / 未查询到更新数据 / 保存数据失败 /"
								+ " 各类型条件必填文案（见类说明，如「企业名称必填」「控股股东姓名必填」「银行卡号必填」等）",
				example = "该状态下不允许编辑")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}