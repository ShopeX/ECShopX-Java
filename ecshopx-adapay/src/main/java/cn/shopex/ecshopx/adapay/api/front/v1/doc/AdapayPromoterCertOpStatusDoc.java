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


package cn.shopex.ecshopx.adapay.api.front.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；认证创建/编辑成功 data（恒 1 键 status=true；真实审核结果查 GET cert 的 cert_status）。
 */
@Schema(name = "AdapayPromoterCertOpStatus")
public class AdapayPromoterCertOpStatusDoc {

	@Schema(description = "固定 true（仅表示流程执行完成，非 AdaPay 开户成功）", example = "true")
	public Boolean status;
}
