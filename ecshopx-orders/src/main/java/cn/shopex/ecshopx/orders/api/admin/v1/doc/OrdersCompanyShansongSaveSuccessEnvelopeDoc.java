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

package cn.shopex.ecshopx.orders.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；保存闪送配置成功信封（**标准 ApiResult**，{@code ResponseEntity.ok(ApiResult.ok(data))}，
 * CompanyRelShansongController.saveInfo）。data 恒 10 键（CompanyRelShansongAdminSaveService.toDataMap:133-146，
 * company_rel_shansong 行；**online/freight_type/is_open 为布尔**，无 business_list、无 "1"/"0" 字符串化——与 GET 端点不同）。
 * 服务（saveInfo:40-113，@Transactional）：按 company_id upsert（selectOne LIMIT 1 → INSERT 或 dirty UPDATE）；
 * UPDATE 0 行（:100-102）或重读 null（:109-111）→ ResourceException「未查询到更新数据」→ HTTP 200 嵌入 422。
 * 副作用：INSERT/UPDATE company_rel_shansong + @ShopLog 非 GET 操作员日志（ShopLogInterceptor.afterCompletion，尽力而为）；
 * 无异步/第三方调用。@Activated(routeAlias="company.shansong.info.save")。
 */
@Schema(name = "OrdersCompanyShansongSaveSuccessEnvelope")
public class OrdersCompanyShansongSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "闪送配置关联行（恒 10 键）")
	public OrdersCompanyShansongSaveDataDoc data;

	@Schema(name = "OrdersCompanyShansongSaveData")
	public static class OrdersCompanyShansongSaveDataDoc {

		@Schema(description = "自增 ID（INSERT 后回填）", example = "1")
		public Long id;

		@Schema(description = "公司 ID（Operator JWT company_id）", example = "1")
		public Long company_id;

		@Schema(description = "闪送商户 ID（trim 后存储）", example = "10001")
		public String shop_id;

		@Schema(description = "App-key（trim 后存储）", example = "ss-app-key")
		public String client_id;

		@Schema(description = "App-密钥（trim 后存储）", example = "ss-app-secret")
		public String app_secret;

		@Schema(description = "是否上线（**布尔**：false 未开启 / true 已开启）", example = "true")
		public Boolean online;

		@Schema(description = "运费承担方（**布尔**：false 商家承担 / true 买家承担）", example = "false")
		public Boolean freight_type;

		@Schema(description = "是否开启（**布尔**：false 未开启 / true 已开启）", example = "true")
		public Boolean is_open;

		@Schema(description = "创建时间（Unix 秒；INSERT 写入，UPDATE 保留；可 null）", example = "1700000000")
		public Integer created;

		@Schema(description = "更新时间（Unix 秒；每次写入刷新；可 null）", example = "1700000000")
		public Integer updated;
	}
}