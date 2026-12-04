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
 * 仅 OpenAPI 文档；腾讯有数参数查询 data（本租户配置单行，恒 11 键 LinkedHashMap 顺序；**app_secret/sandbox_app_secret 明文透出**；created_at/updated_at 不透出）。
 * **无配置行 → HTTP 200 空响应体（byte[0]，Content-Type application/json，非 JSON）**。
 */
@Schema(name = "YoushuQueryData")
public class YoushuQueryDataDoc {

	@Schema(description = "配置行 id", example = "1")
	public Long id;

	@Schema(description = "公司 id", example = "1")
	public Long company_id;

	@Schema(description = "有数 merchant_id", example = "10001")
	public String merchant_id;

	@Schema(description = "有数 app_id（正式）", example = "youshu_app_id")
	public String app_id;

	@Schema(description = "有数 app_secret（正式；**明文透出**）", example = "youshu_app_secret")
	public String app_secret;

	@Schema(description = "有数后端 api url（正式）", example = "https://api.youshu.example.com")
	public String api_url;

	@Schema(description = "有数 app_id（沙箱）", example = "sandbox_app_id")
	public String sandbox_app_id;

	@Schema(description = "有数 app_secret（沙箱；**明文透出**）", example = "sandbox_app_secret")
	public String sandbox_app_secret;

	@Schema(description = "有数后端 api url（沙箱）", example = "https://sandbox.youshu.example.com")
	public String sandbox_api_url;

	@Schema(description = "小程序名称", example = "示例小程序")
	public String weapp_name;

	@Schema(description = "小程序 app_id", example = "wx1234567890abcdef")
	public String weapp_app_id;
}
