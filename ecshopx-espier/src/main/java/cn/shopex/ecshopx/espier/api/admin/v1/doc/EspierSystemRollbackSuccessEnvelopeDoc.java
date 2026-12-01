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

package cn.shopex.ecshopx.espier.api.admin.v1.doc;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 仅 OpenAPI 文档；回滚成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * UpgradeController.rollback）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code UpgradeRollbackService.rollback}：espier.upgrade.storage-root 未配置 → 跳过文件操作仍成功；
 * 按 {storageRoot}/upgrade/oldfiles.txt 逐行恢复 .bak 备份（去 .bak 后缀写回原路径并删备份）；
 * 按 newfiles.txt 删除升级新增文件并向上递归清理空目录；**所有 IO 失败仅 log.warn 吞掉（best-effort），本路径不抛业务异常**。
 * @Activated(routeAlias="espier.system.rollback")。
 */
@Schema(name = "EspierSystemRollbackSuccessEnvelope")
public class EspierSystemRollbackSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierSystemRollbackDataDoc data;

	@Schema(name = "EspierSystemRollbackData")
	public static class EspierSystemRollbackDataDoc {

		@Schema(description = "操作是否成功（固定 true；storage-root 未配置/清单缺失/单行 IO 失败均不影响）", example = "true")
		public Boolean status;
	}
}