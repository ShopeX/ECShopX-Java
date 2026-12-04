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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；核销记录列表成功信封（标准 ApiResult）。只读，无写库/异步/第三方副作用。
 * 方法级 @DingoResponse(notFound=true)：静态资源 404 时 Dingo {data:{message:"404 Not Found",status_code:404}}（本映射正常触达不到）。
 * @Activated(routeAlias="selfhelp.registrationRecord.verify_log")。
 */
@Schema(name = "SelfserviceRegistrationVerifyLogSuccessEnvelope")
public class SelfserviceRegistrationVerifyLogSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分页结果（恒 2 键）")
	public SelfserviceRegistrationVerifyLogDataDoc data;
}
