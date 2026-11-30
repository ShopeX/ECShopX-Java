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
 * 仅 OpenAPI 文档；售后原因列表成功信封，对应运行时 {@code ApiResult.ok(List<String>)}
 * （{@code AftersalesReasonSaveService.getSreasonList} isAdmin=true：Redis 未配置/非法内容恒 []，
 * 不返回前台默认原因）。
 */
@Schema(name = "AftersalesReasonListSuccessEnvelope")
public class AftersalesReasonListSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@ArraySchema(
			schema = @Schema(type = "string", example = "不想要了"),
			arraySchema =
					@Schema(
							description =
									"售后原因文案数组（商家自定义，Redis aftersalesreason_{lang}{company_id}；"
											+ "未配置/值空/\"null\"/\"0\"/非数组/含非字符串/解析失败均为 []）"))
	public List<String> data;
}