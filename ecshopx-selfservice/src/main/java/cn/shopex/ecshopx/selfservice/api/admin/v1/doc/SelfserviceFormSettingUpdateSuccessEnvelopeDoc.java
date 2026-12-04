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


package cn.shopex.ecshopx.selfservice.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；更新表单元素配置项成功信封（标准 ApiResult，FormSettingCreateService.updateData）。
 * data=更新行 toRow 恒 14 键（updated=now；options 覆盖或保留旧值）。
 * 副作用（@Transactional）：UPDATE form_setting（updateById；0 行 → 422）+ 多语言 field_title 更新。PUT 触发 @ShopLog。
 * @Activated(routeAlias="selfhelp.form.edit")。
 */
@Schema(name = "SelfserviceFormSettingUpdateSuccessEnvelope")
public class SelfserviceFormSettingUpdateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "更新行（恒 14 键）")
	public SelfserviceFormSettingListRowDoc data;
}
