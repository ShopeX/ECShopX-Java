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
 * 仅 OpenAPI 文档；顺丰BSP设置保存成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * SfbspController.setSfbspSetting:68-70）。data 恒 1 键 status（布尔，固定 true）。
 * 副作用：Redis 写 SFBSPConfigSetting:{sha1(companyId)}（config 整体 JSON 序列化覆盖旧值；缺失存 null）。
 * @ShopLog 非 GET 操作员日志（尽力而为）。@Activated(routeAlias="trade.sfbsp.setting.set")。
 */
@Schema(name = "OrdersSfbspSettingSaveSuccessEnvelope")
public class OrdersSfbspSettingSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "保存结果（恒 1 键）")
	public OrdersSfbspSettingSaveDataDoc data;

	@Schema(name = "OrdersSfbspSettingSaveData")
	public static class OrdersSfbspSettingSaveDataDoc {

		@Schema(description = "固定布尔 true（已写入 Redis）", example = "true")
		public Boolean status;
	}
}