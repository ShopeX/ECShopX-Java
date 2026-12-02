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

package cn.shopex.ecshopx.kaquan.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除卡券包成功信封（标准 ApiResult，PackageController.deletePackage）。
 * data 固定 {status:true}；**幂等**：行不存在（更新 0 行）亦成功。
 * 副作用（事务）：card_package 按 package_id+company_id 软删除（row_status=0）；类级 @ShopLog 于非 GET 完成后写操作员日志。
 */
@Schema(name = "PackageDeleteSuccessEnvelope")
public class PackageDeleteSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "删除结果")
	public PackageDeleteDataDoc data;

	@Schema(name = "PackageDeleteData")
	public static class PackageDeleteDataDoc {

		@Schema(description = "固定 true（幂等：行不存在亦成功）", example = "true")
		public Boolean status;
	}
}