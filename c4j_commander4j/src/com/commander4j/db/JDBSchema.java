package com.commander4j.db;

/**
 * @author David Garratt
 *
 * Project Name : Commander4j
 *
 * Filename     : JDBSchema.java
 *
 * Package Name : com.commander4j.db
 *
 * License      : GNU General Public License
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as
 * published by the Free Software Foundation, either version 3 of the
 * License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public
 * License along with this program.  If not, see
 * http://www.commander4j.com/website/license.html.
 *
 */


import java.sql.Statement;
import java.util.LinkedList;

import javax.swing.JOptionPane;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

import com.commander4j.app.JVersion;
import com.commander4j.gui.JLabel4j_status;
import com.commander4j.sys.Common;
import com.commander4j.sys.JHost;
import com.commander4j.util.JSplashScreenUtils;
import com.commander4j.util.JUtility;
import com.commander4j.xml.JXMLSchema;


public class JDBSchema {

	private JHost hst = new JHost();
	private String dbErrorMessage;
	private String sessionID;

//	private final Logger logger = org.apache.logging.log4j.LogManager.getLogger(JDBSchema.class);

	private void setSessionID(String session)
	{
		sessionID = session;
	}

	private String getSessionID()
	{
		return sessionID;
	}

	public JDBSchema(String session, JHost host)
	{
		setSessionID(session);
		setHost(host);
	}

	private void setErrorMessage(String errorMsg)
	{
		if (errorMsg.isEmpty() == false)
		{
		}
		dbErrorMessage = errorMsg;
	}

	public String getErrorMessage()
	{
		return dbErrorMessage;
	}

	public String getSchemaName()
	{
		String result = "";
		result = com.commander4j.util.JUtility.replaceNullStringwithBlank(hst.getDatabaseParameters().getjdbcDatabaseSchema());
		if (result.equals("") == false)
		{
			result = result + ".";
		}
		return result;
	}

	public JDBUpdateRequest validate(boolean showWarnings)
	{
		JDBUpdateRequest result = new JDBUpdateRequest();

		JDBTable table = new JDBTable(hst.getSiteNumber(), getSessionID(), hst.getDatabaseParameters().getjdbcDatabaseSchema() + "SYS_CONTROL");
		if (table.isValidTable() == false)
		{
			hst.setSchemaVersion(-1);
			result.schema_CURVersion = -1;
			result.schema_NEWVersion = JVersion.getSchemaVersion();
			result.schema_updateRequired = true;

			result.program_NEWVersion = Double.valueOf("-1");
			result.program_CURVersion = JVersion.getProgramVersionValue();
			result.program_updateRequired = true;

			if (showWarnings)
			{
				JUtility.errorBeep();
				JSplashScreenUtils.hide();
				JOptionPane.showMessageDialog(null, "One or more missing application tables, please run Commander4j Setup", "Error", JOptionPane.ERROR_MESSAGE);
				System.exit(0);
			}
		} else
		{
			JDBControl ctrl = new JDBControl(hst.getSiteNumber(), getSessionID());
			if (ctrl.getProperties("SCHEMA VERSION") == false)
			{
				ctrl.create("SCHEMA VERSION", "0", "Database Schema Version");
			}

			hst.setSchemaVersion(Integer.valueOf(ctrl.getKeyValue()));

			int newVersion = JXMLSchema.getSchemaVersion();

			if (hst.getSchemaVersion() < newVersion)
			{
				result.schema_CURVersion = Integer.valueOf(ctrl.getKeyValue());
				result.schema_NEWVersion = JVersion.getSchemaVersion();
				result.schema_updateRequired = true;
				if (showWarnings)
				{
					JUtility.errorBeep();

					JSplashScreenUtils.hide();

					int answer = JOptionPane.showConfirmDialog(
							null,
							"Database Schema is out of date.\nPlease use Commander4j Setup program to upgrade.\nDetected version [" + String.valueOf(Common.hostList.getHost(hst.getSiteNumber()).getSchemaVersion()) + "], Expected version ["
									+ String.valueOf(newVersion) + "]\nContinue with application logon ?", "Database Schema", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);

					if (answer == JOptionPane.NO_OPTION)
					{
						System.exit(0);
					} else
					{
						JSplashScreenUtils.show();
					}
				}
			}

			if (ctrl.getProperties("PROGRAM VERSION") == false)
			{
				ctrl.create("PROGRAM VERSION", JVersion.getProgramVersion(), "Application Version");
			}

			result.program_CURVersion = Double.valueOf(ctrl.getKeyValue("PROGRAM VERSION"));
			result.program_NEWVersion = Double.valueOf(JVersion.getProgramVersion());

			if (result.program_CURVersion < result.program_NEWVersion)
			{
				result.program_updateRequired = true;
				if (result.program_NEWVersion > result.program_CURVersion)
				{

					JSplashScreenUtils.hide();

					if (showWarnings)
					{
						int answer = JOptionPane.showConfirmDialog(null,
								"Your database is configured to expect program version " + String.valueOf(result.program_CURVersion) +
								"\nYou appear to be running version " + String.valueOf(result.program_NEWVersion)
								+ " of the application.\n\nPlease run the Setup4j Configuration to update your database.\nContinue with application logon ?",
								"Program Version", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);
						if (answer == JOptionPane.NO_OPTION)
						{
							System.exit(0);
						} else
						{
							JSplashScreenUtils.show();
						}
					}
				}

			}

			else
			{
				result.program_updateRequired = false;
				if (result.program_NEWVersion < result.program_CURVersion)
				{
					JSplashScreenUtils.hide();

					if (showWarnings)
					{
						int answer = JOptionPane.showConfirmDialog(null, "You appear to be running version "+JVersion.getProgramVersion()+"\nPlease install Commander4j " + String.valueOf(result.program_CURVersion)
								 + "\n\nContinue with application logon ?", "Program Version", JOptionPane.YES_NO_OPTION, 0, Common.icon_confirm_16x16);
						if (answer == JOptionPane.NO_OPTION)
						{
							System.exit(0);
						} else
						{
							JSplashScreenUtils.show();
						}
					}

				}

			}
		}

		return result;
	}

	/**
	 * Applies a screen update on the event dispatch thread : at once if that is
	 * the calling thread, otherwise posted to it.
	 */
	private static void updateScreen(Runnable update)
	{
		if (SwingUtilities.isEventDispatchThread())
		{
			update.run();
		}
		else
		{
			SwingUtilities.invokeLater(update);
		}
	}

	/**
	 * Executes the schema statements. Setup4j calls this from a background
	 * thread so that its window stays live during a long update ; the progress
	 * bar and status label are then updated through the event dispatch thread.
	 * If called on the event dispatch thread itself the two components are
	 * painted at once, as before.
	 */
	public boolean executeDDL(LinkedList<JDBDDL> ddl, final JProgressBar progress, final JLabel4j_status commandLabel)
	{
		Statement stmtupdate;
		boolean result = true;
		final int sze = ddl.size();
		final boolean onEventThread = SwingUtilities.isEventDispatchThread();
		String command = "";

		if (sze > 0)
		{

			updateScreen(new Runnable()
			{
				public void run()
				{
					progress.setMinimum(0);
					progress.setMaximum(sze - 1);
					progress.setStringPainted(true);
				}
			});
			try
			{
				stmtupdate = hst.getConnection(getSessionID()).createStatement();

				for (int l = 0; l < sze; l++)
				{
					try
					{
						command = (ddl.get(l).getText().trim());

						final int progressValue = l;
						final String commandText = command.toLowerCase();
						updateScreen(new Runnable()
						{
							public void run()
							{
								progress.setValue(progressValue);
								commandLabel.setText(commandText);
								if (onEventThread)
								{
									progress.paintImmediately(0, 0, progress.getWidth(), progress.getHeight());
									commandLabel.paintImmediately(0, 0, commandLabel.getWidth(), commandLabel.getHeight());
								}
							}
						});

						if (command.equalsIgnoreCase("null") == false)
						{
//							if (command.toLowerCase().contains("view_"))
//							{
//								logger.debug(command);
//							}
							stmtupdate.executeUpdate(ddl.get(l).getText());
							hst.getConnection(getSessionID()).commit();
						}
						ddl.get(l).setError("Success");
					} catch (Exception ex)
					{
						result = false;
						String err = ex.getMessage();
						ddl.get(l).setError(err);
						ddl.get(l).setErrorCount(ddl.get(l).getErrorCount() + 1);
					}
				}

			} catch (Exception ex)
			{
				setErrorMessage(ex.getMessage());
			}
		}
		updateScreen(new Runnable()
		{
			public void run()
			{
				commandLabel.setText("");
			}
		});
		return result;
	}

	public void setHost(JHost host)
	{
		hst = host;
	}

}
