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


package cn.shopex.ecshopx.youshu.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；腾讯有数参数查询成功信封（标准 ApiResult；**无配置行时改回 HTTP 200 空响应体**）。
 * @Activated(routeAlias="dataAnalysis.youshu.query")；类级 DINGO/DINGO_422 + unauthorized=true + notFound=true；GET 不触发类级 @ShopLog；只读无副作用。
 */
@Schema(name = "YoushuQuerySuccessEnvelope")
public class YoushuQuerySuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "配置单行（恒 11 键；见 YoushuQueryData）")
	public YoushuQueryDataDoc data;
}
