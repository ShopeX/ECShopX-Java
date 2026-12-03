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

package cn.shopex.ecshopx.popularize.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取分销配置成功信封（**标准 ApiResult**，SettingController.getConfig:64）。
 * data = 分销配置对象（24 键上限，见 PopularizeConfigData）。恒对象（Redis 缺失走缺省模板）。
 * 副作用：无（Redis 读 + 积分规则读）；GET 不触发 @ShopLog。@Activated(routeAlias="popularize.config.get")。
 */
@Schema(name = "PopularizeConfigGetSuccessEnvelope")
public class PopularizeConfigGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "分销配置（24 键上限）")
	public PopularizeConfigDataDoc data;
}