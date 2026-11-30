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

import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * 仅 OpenAPI 文档；更新售后备注成功信封，对应运行时 {@code ApiResult.ok(List<Map>)}
 * （data 为售后主行数组：{@code AftersalesAdminDetailService.mapAftersalesMainRow} 35 键原样，
 * 未经 PhpParityApplier；行结构见 {@code AftersalesRefundCheckRowDoc}）。
 */
@Schema(name = "AftersalesRemarkUpdateSuccessEnvelope")
public class AftersalesRemarkUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(implementation = AftersalesRefundCheckRowDoc.class),
			arraySchema =
					@Schema(
							description =
									"更新后（或仅回读）的售后主行数组（35 键原样；同单号多行时逐行返回，通常 1 行）"))
	public List<AftersalesRefundCheckRowDoc> data;
}