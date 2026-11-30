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

package cn.shopex.ecshopx.datacube.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；sourceIds 非数组平铺信封（**真实 HTTP 400**）。
 * {@code BadRequestException("参数格式错误: source_ids 须为数组")}（SourcesMonitorsController:478）；
 * 类级 @DingoResponse badRequest 缺省 NONE → {@code GlobalExceptionHandler.handleBadRequest} 走
 * {@code ResponseEntity.status(400).body(ApiResult.fail(400, message))}，NON_NULL data 省略。
 * 区别于 monitor_id/sourceIds 缺失・空数组（ResourceException → 200 嵌入 422）。
 */
@Schema(name = "DatacubeMonitorsRelSourcesBadRequestEnvelope")
public class DatacubeMonitorsRelSourcesBadRequestEnvelopeDoc {

	@Schema(description = "业务码，固定 400", example = "400")
	public Integer code;

	@Schema(description = "错误文案，固定 参数格式错误: source_ids 须为数组", example = "参数格式错误: source_ids 须为数组")
	public String msg;
}