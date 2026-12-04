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
 * 仅 OpenAPI 文档；新增报名活动成功信封（标准 ApiResult，RegistrationActivityCreateService.createData，@Transactional）。
 * 副作用：INSERT registration_activity + 多语言写表 outside_item_multi_lang_mod_lang_{lang}（9 字段：activity_name/place/area/address/
 * intro/join_tips/submit_form_tips/content/pics，table/module=selfservice_registration_activity）+ rel_shop 关联行
 * （店铺列表逐行 INSERT；未提供店铺时写一行 distributor_id=0）+ 按 is_sms_notice 开启/关闭短信模板 registration_result_notice
 * （sms_template 存在则 UPDATE is_open，否则按默认模板 INSERT）。POST 触发 @ShopLog。@Activated(routeAlias="selfhelp.registrationActivity.add")。
 */
@Schema(name = "SelfserviceRegistrationActivityCreateSuccessEnvelope")
public class SelfserviceRegistrationActivityCreateSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "新增行（恒 31 键）")
	public SelfserviceRegistrationActivityCreateRowDoc data;
}
