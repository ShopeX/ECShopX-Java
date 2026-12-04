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


package cn.shopex.ecshopx.reservation.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；data 根 Map（键=星期名，值=内层对象）。键集证据：写入侧 defaultData[].name 任意非空字符串；
 * 消费侧 WorkShiftListService 按 monday..sunday 匹配（WEEK_KEY_ORDER）。其余键运行时透传。
 */
@Schema(name = "DefaultWorkShiftGetRoot")
public class DefaultWorkShiftGetRootDoc {

	@Schema(description = "周一默认班次")
	public DefaultWorkShiftGetInnerDoc monday;

	@Schema(description = "周二默认班次")
	public DefaultWorkShiftGetInnerDoc tuesday;

	@Schema(description = "周三默认班次")
	public DefaultWorkShiftGetInnerDoc wednesday;

	@Schema(description = "周四默认班次")
	public DefaultWorkShiftGetInnerDoc thursday;

	@Schema(description = "周五默认班次")
	public DefaultWorkShiftGetInnerDoc friday;

	@Schema(description = "周六默认班次")
	public DefaultWorkShiftGetInnerDoc saturday;

	@Schema(description = "周日默认班次")
	public DefaultWorkShiftGetInnerDoc sunday;
}
