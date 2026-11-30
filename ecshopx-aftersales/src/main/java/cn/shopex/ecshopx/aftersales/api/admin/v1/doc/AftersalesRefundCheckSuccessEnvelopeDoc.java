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

package cn.shopex.ecshopx.aftersales.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；售后退款审核成功信封，对应运行时 {@code ApiResult.ok(Map)}
 * （data 固定 {status:true,result}；result 单号为审核后主行对象、批量为逐单主行数组，
 * 见 {@code AftersalesRefundCheckRowDoc}）。
 */
@Schema(name = "AftersalesRefundCheckSuccessEnvelope")
public class AftersalesRefundCheckSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "审核结果")
	public AftersalesRefundCheckDataDoc data;

	@Schema(name = "AftersalesRefundCheckData")
	public static class AftersalesRefundCheckDataDoc {

		@Schema(description = "受理状态，成功固定 true", example = "true")
		public Boolean status;

		@Schema(
				description =
						"审核结果：单号形态为审核后售后主行对象（35 键，见 AftersalesRefundCheckRow）；"
								+ "批量形态（aftersales_bn 为数组/\"[\" 开头字符串）为该主行的数组（元素结构相同，见批量 example）")
		public Object result;
	}
}