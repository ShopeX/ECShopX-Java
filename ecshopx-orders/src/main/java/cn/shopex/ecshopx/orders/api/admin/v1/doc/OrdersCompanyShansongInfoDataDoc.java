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
import java.util.Map;

/**
 * 仅 OpenAPI 文档；闪送配置信息响应 data（CompanyRelShansongAdminSaveService.getInfo:115-127）。
 * 行存在时 10 行键（toDataMap:133-146）+ business_list；**online/is_open 覆写为 "1"/"0" 字符串**
 * （shansongOnlineOpenToResponseString:129-131，true→"1" 否则→"0"），**freight_type 保持布尔**（未字符串化）。
 * 行不存在时仅 business_list（恒在）。business_list 为静态字典 11 固定键（ShansongShopBusinessList:28-40；
 * 键为数字字符串，无法作 Java 字段名，以 Map + 全量真实 example + description 枚举表达）。
 * 行键类型证据：CompanyRelShansong 域（id/company_id Long、shop_id/client_id/app_secret String、
 * online/freight_type/is_open Boolean、created/updated Integer 可 null）。
 */
@Schema(name = "OrdersCompanyShansongInfoData")
public class OrdersCompanyShansongInfoDataDoc {

	@Schema(description = "自增 ID（条件键，行存在时）", example = "1")
	public Long id;

	@Schema(description = "公司 ID（条件键，行存在时）", example = "1")
	public Long company_id;

	@Schema(description = "闪送商户 ID（条件键，行存在时）", example = "10001")
	public String shop_id;

	@Schema(description = "App-key（条件键，行存在时）", example = "ss-app-key")
	public String client_id;

	@Schema(description = "App-密钥（条件键，行存在时）", example = "ss-app-secret")
	public String app_secret;

	@Schema(description = "是否上线（条件键，行存在时；**\"1\"/\"0\" 字符串**：0 未开启 / 1 已开启，null 归一 \"0\"）", example = "1")
	public String online;

	@Schema(description = "运费承担方（条件键，行存在时；**布尔，未字符串化**：false 商家承担 / true 买家承担；可 null）", example = "false")
	public Boolean freight_type;

	@Schema(description = "是否开启（条件键，行存在时；**\"1\"/\"0\" 字符串**：0 未开启 / 1 已开启，null 归一 \"0\"）", example = "1")
	public String is_open;

	@Schema(description = "创建时间（Unix 秒；条件键，行存在时；可 null）", example = "1700000000")
	public Integer created;

	@Schema(description = "更新时间（Unix 秒；条件键，行存在时；可 null）", example = "1700000000")
	public Integer updated;

	@Schema(
			description = "闪送商户经营类目字典（恒在；静态 11 固定键：1 文件 / 3 数码 / 5 蛋糕 / 6 餐饮 / 7 鲜花 / 9 汽配 / "
					+ "10 其他 / 12 母婴 / 13 医药健康 / 15 商超 / 16 水果；"
					+ "证据 ShansongShopBusinessList:28-40；键为数字字符串，example 为全量真实字典）",
			example = "{\"1\":\"文件\",\"3\":\"数码\",\"5\":\"蛋糕\",\"6\":\"餐饮\",\"7\":\"鲜花\",\"9\":\"汽配\","
					+ "\"10\":\"其他\",\"12\":\"母婴\",\"13\":\"医药健康\",\"15\":\"商超\",\"16\":\"水果\"}")
	public Map<String, String> business_list;
}