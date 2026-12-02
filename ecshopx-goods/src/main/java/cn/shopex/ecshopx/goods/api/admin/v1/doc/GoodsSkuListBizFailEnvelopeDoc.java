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

package cn.shopex.ecshopx.goods.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.Map;

/**
 * 仅 OpenAPI 文档；SKU 列表业务/参数失败包装信封（**HTTP 仍 200**）。
 * 证据：{@code GoodsAdminV1ExceptionAdvice}（@RestControllerAdvice basePackages=goods.api.admin.v1，
 * HIGHEST_PRECEDENCE，先于 LOWEST_PRECEDENCE 的 GlobalExceptionHandler）处理 BadRequestException/ResourceException：
 * 无嵌入码时 status_code=422，写出 {"data":{message,status_code[,errors]}}（无真实 400/422）。
 * 文案：获取商品列表出错.（page/pageSize 缺失——嵌入 422 + errors.page/pageSize=["validation.required"]——或非数字/page&lt;1；
 * SKU 模式无 ID 过滤且 pageSize&lt;1 同文案无 errors）；operate_source 仅支持 platform 或 supplier；
 * 公司信息缺失（JWT company_id 缺失，ResourceException）；查询条件不完整（供应商 SKU 模式空结果，ResourceException）。
 */
@Schema(
		name = "GoodsSkuListBizFailEnvelope",
		description = "业务/参数失败包装信封（HTTP 200，data.status_code=422；GoodsAdminV1ExceptionAdvice）")
public class GoodsSkuListBizFailEnvelopeDoc {

	@Schema(description = "错误详情")
	public GoodsSkuListBizFailDataDoc data;

	@Schema(name = "GoodsSkuListBizFailData")
	public static class GoodsSkuListBizFailDataDoc {

		@Schema(
				description =
						"错误文案：获取商品列表出错. / operate_source 仅支持 platform 或 supplier / 公司信息缺失 / 查询条件不完整",
				example = "获取商品列表出错.")
		public String message;

		@Schema(description = "嵌入状态码，固定 422（HTTP 仍为 200）", example = "422")
		public Integer status_code;

		@Schema(
				description = "字段错误（**条件键**：仅 page/pageSize 缺失时出现；键为缺失字段名，值固定 [\"validation.required\"]）",
				example = "{\"page\":[\"validation.required\"],\"pageSize\":[\"validation.required\"]}")
		public Map<String, List<String>> errors;
	}
}