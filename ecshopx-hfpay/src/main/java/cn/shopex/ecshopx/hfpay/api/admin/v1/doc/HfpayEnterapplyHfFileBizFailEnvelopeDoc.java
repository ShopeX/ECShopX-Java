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
 * 仅 OpenAPI 文档；汇付文件上传业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：**ecshopx-hfpay 无包级 ExceptionAdvice**，{@code GlobalExceptionHandler} 类级 @DingoResponse
 * （resource=DINGO/badRequest=DINGO_422）分支：BadRequest/Resource 均写出 {"data":{message,status_code:422}}（无真实 400/422）。
 * 文案：文件不能为空 / 缺少必填参数: trans_type / 缺少必填参数: attach_type（BadRequest）；
 * 汇付天下参数未配置（storageRoot/Redis 配置缺失・解析失败・mer_cust_id/pfx_password/pfx_file/ca/oca 缺失・证书写入 IO 失败）；
 * 解密错误（文件读取 IO/汇付 HTTP 4xx・5xx/网络异常/空响应/JSON 解析/check_value 缺失/验签・PKIX 失败）；
 * 签名错误（PKCS7 签名失败/cfca 日志配置文件缺失）；汇付 resp_desc 透传（resp_code 非 C00000/C00001/C00002；desc null → 汇付接口返回失败）。
 * 本条上述异常均不带 fieldErrors，故无 errors 键。
 */
@Schema(
		name = "HfpayEnterapplyHfFileBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；类级 Dingo）")
public class HfpayEnterapplyHfFileBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public HfpayEnterapplyHfFileBizFailDataDoc data;

	@Schema(name = "HfpayEnterapplyHfFileBizFailData")
	public static class HfpayEnterapplyHfFileBizFailDataDoc {

		@Schema(
				description =
						"错误文案：文件不能为空 / 缺少必填参数: trans_type / 缺少必填参数: attach_type /"
								+ " 汇付天下参数未配置 / 解密错误 / 签名错误 / 汇付接口返回失败 / 汇付 resp_desc 透传",
				example = "文件不能为空")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;
	}
}