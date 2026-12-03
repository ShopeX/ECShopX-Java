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

package cn.shopex.ecshopx.pointsmall.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；获取基础设置成功信封（**标准 ApiResult**，SettingController.getSetting:154）。
 * data = 缺省模板 + Redis pointsmall_setting hash（field=companyId）JSON putAll 覆盖
 * （PointsmallFrontSettingReadService.getAdminBaseSetting:55-61 + defaultBaseSetting:110-120）。
 * 固定键 4：freight_type（缺省 cash）/proportion（缺省字符串 "1"）/rounding_mode（缺省 down）/
 * entrance（缺省 {mobileterminal_openstatus:false, pc_openstatus:false}；**保存端归一为 mobile_openstatus/pc_openstatus**，
 * 存储原样透出不做 H5 normalize）。Redis 覆盖可含额外键（不列契约）。
 * 副作用：无（Redis 读）；GET 不触发 @ShopLog。@Activated(routeAlias="pointsmall.setting.get")。
 */
@Schema(name = "PointsmallSettingGetSuccessEnvelope")
public class PointsmallSettingGetSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "基础设置（缺省 + Redis 覆盖）")
	public PointsmallSettingGetDataDoc data;

	@Schema(name = "PointsmallSettingGetData")
	public static class PointsmallSettingGetDataDoc {

		@Schema(description = "运费类型（缺省 cash；point 时按 proportion/rounding_mode 换算）", example = "cash")
		public String freight_type;

		@Schema(description = "积分换算比例（缺省字符串 \"1\"；存储原样）", example = "1")
		public Object proportion;

		@Schema(description = "取整模式（缺省 down；up 向上取整）", example = "down")
		public String rounding_mode;

		@Schema(description = "入口开关（缺省 {mobileterminal_openstatus:false,pc_openstatus:false}；保存后为 {mobile_openstatus,pc_openstatus} 布尔；存储原样）",
				example = "{\"mobile_openstatus\":false,\"pc_openstatus\":false}")
		public PointsmallSettingEntranceDoc entrance;
	}

	@Schema(name = "PointsmallSettingEntrance", description = "入口开关（键随存储：缺省 mobileterminal_openstatus/pc_openstatus；保存后 mobile_openstatus/pc_openstatus）")
	public static class PointsmallSettingEntranceDoc {

		@Schema(description = "【缺省模板键】移动端入口开关（Boolean false）", example = "false")
		public Boolean mobileterminal_openstatus;

		@Schema(description = "【保存后键】移动端入口开关（Boolean；保存端严格 \"true\" 归一）", example = "false")
		public Boolean mobile_openstatus;

		@Schema(description = "PC 端入口开关（Boolean）", example = "false")
		public Boolean pc_openstatus;
	}
}