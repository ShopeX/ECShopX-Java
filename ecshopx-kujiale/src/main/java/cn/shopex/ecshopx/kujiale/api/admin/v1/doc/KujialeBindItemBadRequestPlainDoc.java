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

package cn.shopex.ecshopx.kujiale.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；绑定设计师作品与商品请求体为空失败（**真实 HTTP 400**，标准 ApiResult 无 data）。
 * 证据：@FlexibleBody required 缺省 true；FlexibleBodyMethodArgumentResolver 空体（无 JSON 字节且 form/query 参数图为空）
 * → BadRequestException「请求体不能为空」；类级 @DingoResponse badRequest 缺省 NONE
 * → GlobalExceptionHandler.handleBadRequest 返回真实 400 ApiResult.fail(400,msg)。
 */
@Schema(name = "KujialeBindItemBadRequestPlain", description = "请求体为空（真实 HTTP 400，标准 ApiResult 无 data）")
public class KujialeBindItemBadRequestPlainDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案，固定：请求体不能为空", example = "请求体不能为空")
	public String msg;
}