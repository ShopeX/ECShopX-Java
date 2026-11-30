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

package cn.shopex.ecshopx.aliyunsms.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；添加场景实例成功信封，对应运行时 {@code ApiResult.ok(Map.of("status", true))}
 * （data 固定 {status:true}）。场景启用/停用/移除接口共用同一成功形态。
 */
@Schema(name = "AliyunsmsSceneItemStatusSuccessEnvelope")
public class AliyunsmsSceneItemStatusSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "受理结果")
	public AliyunsmsSceneItemStatusDataDoc data;

	@Schema(name = "AliyunsmsSceneItemStatusData")
	public static class AliyunsmsSceneItemStatusDataDoc {

		@Schema(description = "操作状态，成功固定 true", example = "true")
		public Boolean status;
	}
}