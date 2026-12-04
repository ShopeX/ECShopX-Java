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


package cn.shopex.ecshopx.theme.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；开屏广告设置保存成功信封（标准 ApiResult）。
 * 副作用：INSERT 或 UPDATE open_screen_ad（每公司一行 upsert；**方法无 @Transactional**；失败 → 422「操作失败」）。
 * POST 触发 @ShopLog。@Activated(routeAlias="openscreenad.set.save")。
 */
@Schema(name = "ThemeOpenScreenAdSaveSuccessEnvelope")
public class ThemeOpenScreenAdSaveSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "结果（恒 1 键）")
	public ThemeOpenScreenAdSaveSuccessDataDoc data;
}
