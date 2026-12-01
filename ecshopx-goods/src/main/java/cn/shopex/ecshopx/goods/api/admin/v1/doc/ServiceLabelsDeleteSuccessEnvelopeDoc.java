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

/**
 * 仅 OpenAPI 文档；删除数值属性成功信封（标准 ApiResult，ServiceLabelsController.deleteServiceLabels）。
 * 证据：{@code ServiceLabelsCreateService.deleteServiceLabels} 返回 LinkedHashMap{status:null}——
 * **data 固定 {status:null}**（Map 值 null 正常序列化，无全局 NON_NULL 配置；ApiResult NON_NULL 仅作用于 code/msg/data 外层）。
 * 副作用（事务）：DELETE service_labels（按 label_id；不存在/他公司/删除 0 行 → 业务失败）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "ServiceLabelsDeleteSuccessEnvelope")
public class ServiceLabelsDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public ServiceLabelsDeleteDataDoc data;

	@Schema(name = "ServiceLabelsDeleteData")
	public static class ServiceLabelsDeleteDataDoc {

		@Schema(description = "固定 null（服务返回 status=null，键保留）", nullable = true)
		public Object status;
	}
}