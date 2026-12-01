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
 * 仅 OpenAPI 文档；升级成功信封（**标准 ApiResult**，{@code ApiResult.ok({status:true})}，
 * UpgradeController.upgrade）。data 恒 1 键 status=true（boolean）。
 * 证据：{@code UpgradeExecuteService.upgrade}：storage-root 校验 → 建 upgrade/{files,baks} 与 bak{yyyyMMddHHmm} 备份目录 →
 * 查管理员 passport → 签名拉取 patch 列表选最新可升级版本 → 签名取 download_url 下载 zip → 解压扫描新文件 →
 * checkAccess 写权限探测 → mergeFile（旧文件备份至 bak 目录并追加 oldfiles.txt；新文件覆盖工作区，新增追加 newfiles.txt）→ 清理 zip 与 files 目录。
 * 各步失败均 ResourceException（HTTP 200 + 嵌入 422），无 BadRequestException。
 * @Activated(routeAlias="espier.system.upgrade")。
 */
@Schema(name = "EspierSystemUpgradeSuccessEnvelope")
public class EspierSystemUpgradeSuccessEnvelopeDoc {

	@Schema(description = "业务码，成功固定 200", example = "200")
	public Integer code;

	@Schema(description = "提示文案，成功固定 success", example = "success")
	public String msg;

	@Schema(description = "操作结果（恒 1 键 status）")
	public EspierSystemUpgradeDataDoc data;

	@Schema(name = "EspierSystemUpgradeData")
	public static class EspierSystemUpgradeDataDoc {

		@Schema(description = "操作是否成功（升级完成固定 true）", example = "true")
		public Boolean status;
	}
}