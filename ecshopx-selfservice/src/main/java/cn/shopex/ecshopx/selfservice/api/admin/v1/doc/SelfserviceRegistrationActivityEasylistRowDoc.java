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
 * 仅 OpenAPI 文档；报名活动精简列表行（RegistrationActivityEasylistService.getEasyDatalist，**恒 5 键**）。
 * activity_name 可被请求语言多语言表非空值覆盖（覆盖失败静默保留原值）。
 */
@Schema(name = "SelfserviceRegistrationActivityEasylistRow")
public class SelfserviceRegistrationActivityEasylistRowDoc {

	@Schema(description = "活动ID", example = "101")
	public Long activity_id;

	@Schema(description = "活动名称（按请求语言读多语言表 activity_name 非空值覆盖并 trim；读失败静默用原值）",
			example = "新品试吃报名")
	public String activity_name;

	@Schema(description = "表单模板ID（未绑定为 0）", example = "1")
	public Long temp_id;

	@Schema(description = "模板名称（form_template.tem_name，限当前公司）；**模板缺失/名称 null 时回退为 temp_id 数值本身**（类型随之为数字）",
			oneOf = {String.class, Long.class}, example = "通用报名表")
	public Object tem_name;

	@Schema(description = "关联店铺名称数组（rel_shop 中 distributor_id>0 去重后查当前公司 distributor.name）；**distributor_id 参数>0 时恒 []**；无关联/店铺不存在为 []", example = "[\"城东门店\",\"城西门店\"]")
	public java.util.List<String> distributor_name;
}
