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


package cn.shopex.ecshopx.shopmenuborder.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；删除平台菜单成功 data（恒 1 键 status=true；**不校验菜单是否存在**——ID 不存在也返回 true）。
 */
@Schema(name = "ShopmenuBorderDeleteSuccessData")
public class ShopmenuBorderDeleteSuccessDataDoc {

	@Schema(description = "删除已执行，恒 true", example = "true")
	public Boolean status;
}
