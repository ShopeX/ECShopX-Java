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
 * 仅 OpenAPI 文档；企业个体户开户业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：缺少 distributor_id / distributor_id 格式错误（BadRequest）；
 * 请先提交资质信息（company_id+distributor_id 无行）；请勿重复开户（status=2/3）；汇付天下参数未配置（配置/证书缺失）；
 * 该类型暂不支持开户（apply_type 非 1/2/3）；未知的企业证照类型（corp_license_type 非 1/2）；
 * 未查询到更新数据（updateApply 行不存在/重查失败）；解密错误 / 签名错误（汇付调用/CFCA 签名验签失败）；
 * 汇付 resp_desc 透传（resp_code 非 C00000/C00001/C00002；desc null → 空串文案）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayEnterapplyHfKaiHuBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayEnterapplyHfKaiHuBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayEnterapplyHfKaiHuBizFailDataDoc data;

	@Schema(name = "HfpayEnterapplyHfKaiHuBizFailData")
	public static class HfpayEnterapplyHfKaiHuBizFailDataDoc {

		@Schema(
				description =
						"错误文案：缺少 distributor_id / distributor_id 格式错误 / 请先提交资质信息 / 请勿重复开户 /"
								+ " 汇付天下参数未配置 / 该类型暂不支持开户 / 未知的企业证照类型 / 未查询到更新数据 /"
								+ " 解密错误 / 签名错误 / 汇付 resp_desc 透传（可为空串）",
				example = "请勿重复开户")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}